import { afterEach, expect, it, vi } from "vite-plus/test";
import worker from "../src/index";

const testEnv = {
	API_SECRET: "test-secret-for-conjecturebot",
	GITHUB_TOKEN: "test-github-token",
};

const githubFile = {
	sha: "test-file-sha",
	content: "Q1JBTkUK",
	encoding: "base64",
};

function mockGitHubRead() {
	vi.stubGlobal(
		"fetch",
		vi.fn(
			async () =>
				new Response(JSON.stringify(githubFile), {
					status: 200,
					headers: { "Content-Type": "application/json" },
				}),
		),
	);
}

afterEach(() => {
	vi.unstubAllGlobals();
});

it("returns API health status without authentication", async () => {
	const response = await worker.fetch(new Request("https://example.com/"), testEnv);

	expect(response.status).toBe(200);

	const body = await response.json<{
		success: boolean;
		message: string;
	}>();

	expect(body.success).toBe(true);
	expect(body.message).toBe("ConjectureBot Sync API is running.");
});

it("rejects requests without authentication", async () => {
	const response = await worker.fetch(new Request("https://example.com/submit"), testEnv);

	expect(response.status).toBe(401);
});

it("rejects incorrect authentication", async () => {
	const response = await worker.fetch(
		new Request("https://example.com/submit", {
			headers: {
				Authorization: "Bearer wrong-secret",
			},
		}),
		testEnv,
	);

	expect(response.status).toBe(401);
});

it("rejects submissions without JSON content type", async () => {
	const response = await worker.fetch(
		new Request("https://example.com/submit", {
			method: "POST",
			headers: {
				Authorization: `Bearer ${testEnv.API_SECRET}`,
			},
			body: JSON.stringify({ word: "CRANE" }),
		}),
		testEnv,
	);

	expect(response.status).toBe(415);
});

it("rejects invalid words", async () => {
	const response = await worker.fetch(
		new Request("https://example.com/submit", {
			method: "POST",
			headers: {
				Authorization: `Bearer ${testEnv.API_SECRET}`,
				"Content-Type": "application/json",
			},
			body: JSON.stringify({ word: "CAT" }),
		}),
		testEnv,
	);

	expect(response.status).toBe(400);
});

it("retrieves the shared dictionary", async () => {
	mockGitHubRead();

	const response = await worker.fetch(
		new Request("https://example.com/dictionary", {
			headers: {
				Authorization: `Bearer ${testEnv.API_SECRET}`,
			},
		}),
		testEnv,
	);

	expect(response.status).toBe(200);

	const body = await response.json<{
		success: boolean;
		words: Array<string>;
	}>();

	expect(body.success).toBe(true);
	expect(body.words).toEqual(["CRANE"]);
});

it("submits a new word to GitHub", async () => {
	let calls = 0;

	vi.stubGlobal(
		"fetch",
		vi.fn(async () => {
			calls++;

			if (calls === 1) {
				return new Response(JSON.stringify(githubFile), {
					status: 200,
				});
			}

			return new Response("{}", { status: 200 });
		}),
	);

	const response = await worker.fetch(
		new Request("https://example.com/submit", {
			method: "POST",
			headers: {
				Authorization: `Bearer ${testEnv.API_SECRET}`,
				"Content-Type": "application/json",
			},
			body: JSON.stringify({ word: "SLATE" }),
		}),
		testEnv,
	);

	expect(response.status).toBe(200);

	const body = await response.json<{
		success: boolean;
		added: boolean;
	}>();

	expect(body.success).toBe(true);
	expect(body.added).toBe(true);
	expect(calls).toBe(2);
});

it("returns 404 for unknown routes", async () => {
	const response = await worker.fetch(new Request("https://example.com/unknown"), testEnv);

	expect(response.status).toBe(404);
});
