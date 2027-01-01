interface ApiResponse {
	success: boolean;
	message: string;
}

function jsonResponse(data: ApiResponse, status: number = 200): Response {
	return new Response(JSON.stringify(data), {
		status,
		headers: {
			"Content-Type": "application/json; charset=utf-8",
			"Cache-Control": "no-store",
		},
	});
}

function isAuthorized(request: Request, env: Env): boolean {
	const authorization = request.headers.get("Authorization");

	return authorization === `Bearer ${env.API_SECRET}`;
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

		// Protected API endpoints
		if (url.pathname === "/submit" || url.pathname === "/dictionary") {
			if (!isAuthorized(request, env)) {
				return jsonResponse(
					{
						success: false,
						message: "Unauthorized.",
					},
					401,
				);
			}

			return jsonResponse(
				{
					success: false,
					message: "Endpoint not implemented yet.",
				},
				501,
			);
		}

		// Unknown route
		return jsonResponse(
			{
				success: false,
				message: "Endpoint not found.",
			},
			404,
		);
	},
} satisfies ExportedHandler<Env>;
