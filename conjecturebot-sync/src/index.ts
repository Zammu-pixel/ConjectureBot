interface GitHubFile {
	sha: string;
	content: string;
	encoding: string;
}

const GITHUB_API =
	"https://api.github.com/repos/Zammu-pixel/ConjectureBot/contents/unchecked-dictionary.txt";

const GITHUB_HEADERS = {
	Accept: "application/vnd.github+json",
	"X-GitHub-Api-Version": "2022-11-28",
	"User-Agent": "ConjectureBot-Sync",
};

function jsonResponse(data: object, status = 200): Response {
	return new Response(JSON.stringify(data), {
		status,
		headers: {
			"Content-Type": "application/json; charset=utf-8",
			"Cache-Control": "no-store",
		},
	});
}

function isAuthorized(request: Request, env: Env): boolean {
	return request.headers.get("Authorization") === `Bearer ${env.API_SECRET}`;
}

function decodeBase64(value: string): string {
	const binary = atob(value.replaceAll(/\s/g, ""));
	const bytes = Uint8Array.from(binary, (character) => character.charCodeAt(0));

	return new TextDecoder().decode(bytes);
}

function encodeBase64(value: string): string {
	const bytes = new TextEncoder().encode(value);
	let binary = "";

	for (const byte of bytes) {
		binary += String.fromCharCode(byte);
	}

	return btoa(binary);
}

async function getGitHubFile(env: Env): Promise<GitHubFile | null> {
	const response = await fetch(`${GITHUB_API}?ref=main`, {
		headers: {
			...GITHUB_HEADERS,
			Authorization: `Bearer ${env.GITHUB_TOKEN}`,
		},
	});

	if (response.status === 404) {
		return null;
	}

	if (!response.ok) {
		throw new Error("GitHub read request failed.");
	}

	return await response.json<GitHubFile>();
}

function getWords(content: string): Array<string> {
	return [
		...new Set(
			content
				.split(/\r?\n/)
				.map((word) => word.trim().toUpperCase())
				.filter((word) => /^[A-Z]{5}$/.test(word)),
		),
	];
}

async function getDictionary(env: Env): Promise<Response> {
	const file = await getGitHubFile(env);

	if (!file) {
		return jsonResponse(
			{
				success: false,
				message: "Dictionary file was not found.",
			},
			502,
		);
	}

	const words = getWords(decodeBase64(file.content));

	return jsonResponse({
		success: true,
		message: "Dictionary retrieved successfully.",
		words,
	});
}

async function submitWord(request: Request, env: Env): Promise<Response> {
	if (!request.headers.get("Content-Type")?.includes("application/json")) {
		return jsonResponse(
			{
				success: false,
				message: "Content-Type must be application/json.",
			},
			415,
		);
	}

	const body = await request.text();

	if (body.length > 1024) {
		return jsonResponse(
			{
				success: false,
				message: "Request body is too large.",
			},
			413,
		);
	}

	let data: unknown;

	try {
		data = JSON.parse(body);
	} catch {
		return jsonResponse(
			{
				success: false,
				message: "Invalid JSON.",
			},
			400,
		);
	}

	if (
		typeof data !== "object" ||
		data === null ||
		!("word" in data) ||
		typeof data.word !== "string" ||
		!/^[A-Z]{5}$/.test(data.word)
	) {
		return jsonResponse(
			{
				success: false,
				message: "Word must contain exactly five uppercase letters.",
			},
			400,
		);
	}

	const word = data.word;

	// Retry if another submission changes the GitHub file.
	for (let attempt = 0; attempt < 3; attempt++) {
		const file = await getGitHubFile(env);

		if (!file) {
			return jsonResponse(
				{
					success: false,
					message: "Dictionary file was not found.",
				},
				502,
			);
		}

		const content = decodeBase64(file.content);
		const words = getWords(content);

		if (words.includes(word)) {
			return jsonResponse({
				success: true,
				message: "Word already exists in the dictionary.",
				added: false,
			});
		}

		const updatedContent = `${content.trimEnd()}${content.trim() ? "\n" : ""}${word}\n`;

		const response = await fetch(GITHUB_API, {
			method: "PUT",
			headers: {
				...GITHUB_HEADERS,
				Authorization: `Bearer ${env.GITHUB_TOKEN}`,
				"Content-Type": "application/json",
			},
			body: JSON.stringify({
				message: `Add ${word} to unchecked dictionary`,
				content: encodeBase64(updatedContent),
				sha: file.sha,
				branch: "main",
			}),
		});

		if (response.ok) {
			return jsonResponse({
				success: true,
				message: "Word added to the shared dictionary.",
				added: true,
			});
		}

		if (response.status !== 409 && response.status !== 422) {
			throw new Error("GitHub update request failed.");
		}
	}

	return jsonResponse(
		{
			success: false,
			message: "Dictionary changed repeatedly. Please retry later.",
		},
		503,
	);
}

export default {
	async fetch(request: Request, env: Env): Promise<Response> {
		const url = new URL(request.url);
		const method = request.method;

		// Public health check
		if (url.pathname === "/") {
			if (method !== "GET") {
				return jsonResponse(
					{
						success: false,
						message: "Method not allowed.",
					},
					405,
				);
			}

			return jsonResponse({
				success: true,
				message: "ConjectureBot Sync API is running.",
			});
		}

		// Protected endpoints
		if (url.pathname !== "/submit" && url.pathname !== "/dictionary") {
			return jsonResponse(
				{
					success: false,
					message: "Endpoint not found.",
				},
				404,
			);
		}

		if (!isAuthorized(request, env)) {
			return jsonResponse(
				{
					success: false,
					message: "Unauthorized.",
				},
				401,
			);
		}

		try {
			if (url.pathname === "/dictionary") {
				if (method !== "GET") {
					return jsonResponse(
						{
							success: false,
							message: "Method not allowed.",
						},
						405,
					);
				}

				return await getDictionary(env);
			}

			if (method !== "POST") {
				return jsonResponse(
					{
						success: false,
						message: "Method not allowed.",
					},
					405,
				);
			}

			return await submitWord(request, env);
		} catch {
			return jsonResponse(
				{
					success: false,
					message: "An internal synchronization error occurred.",
				},
				502,
			);
		}
	},
} satisfies ExportedHandler<Env>;
