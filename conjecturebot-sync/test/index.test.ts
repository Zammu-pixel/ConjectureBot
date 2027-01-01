
import { expect, it } from "vite-plus/test";
import worker from "../src/index";

const testEnv = {
    API_SECRET: "test-secret-for-conjecturebot",
};

it("returns API health status without authentication", async () => {
    const response = await worker.fetch(
        new Request("https://example.com/"),
        testEnv
    );

    expect(response.status).toBe(200);

    const body = await response.json<{
        success: boolean;
        message: string;
    }>();

    expect(body.success).toBe(true);
    expect(body.message).toBe("ConjectureBot Sync API is running.");
});

it("rejects requests without authentication", async () => {
    const response = await worker.fetch(
        new Request("https://example.com/submit"),
        testEnv
    );

    expect(response.status).toBe(401);
});

it("rejects incorrect authentication", async () => {
    const response = await worker.fetch(
        new Request("https://example.com/submit", {
            headers: {
                Authorization: "Bearer wrong-secret",
            },
        }),
        testEnv
    );

    expect(response.status).toBe(401);
});

it("accepts valid authentication on submit", async () => {
    const response = await worker.fetch(
        new Request("https://example.com/submit", {
            method: "POST",
            headers: {
                Authorization: `Bearer ${testEnv.API_SECRET}`,
            },
        }),
        testEnv
    );

    expect(response.status).toBe(501);
});

it("accepts valid authentication on dictionary", async () => {
    const response = await worker.fetch(
        new Request("https://example.com/dictionary", {
            headers: {
                Authorization: `Bearer ${testEnv.API_SECRET}`,
            },
        }),
        testEnv
    );

    expect(response.status).toBe(501);
});

it("returns 404 for unknown routes", async () => {
    const response = await worker.fetch(
        new Request("https://example.com/unknown"),
        testEnv
    );

    expect(response.status).toBe(404);
});
