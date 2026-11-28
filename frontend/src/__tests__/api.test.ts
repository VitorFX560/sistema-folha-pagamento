import { ApiError, api } from "../api";
import type { NovoColaborador } from "../types";

describe("Camada de API do frontend (src/api.ts)", () => {
  const originalFetch = globalThis.fetch;

  beforeEach(() => {
    jest.clearAllMocks();
  });

  afterAll(() => {
    globalThis.fetch = originalFetch;
  });

  test("deve buscar lista de colaboradores com sucesso", async () => {
    const mockLista = [
      { matricula: 1, nome: "Ana", salarioBase: 3000, tipo_colaborador: "PADRAO" as const },
    ];
    globalThis.fetch = jest.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: jest.fn().mockResolvedValue(mockLista),
    } as unknown as Response);

    const resultado = await api.colaboradores();
    expect(resultado).toEqual(mockLista);
    expect(globalThis.fetch).toHaveBeenCalledTimes(1);
  });

  test("deve cadastrar colaborador enviando POST com JSON", async () => {
    const novo: NovoColaborador = {
      nome: "Bruno",
      salarioBase: 2500,
      tipo_colaborador: "COMISSIONADO",
      valorVendas: 5000,
      percentualComissao: 10,
    };
    const criado = { matricula: 2, ...novo };

    globalThis.fetch = jest.fn().mockResolvedValue({
      ok: true,
      status: 201,
      json: jest.fn().mockResolvedValue(criado),
    } as unknown as Response);

    const resultado = await api.cadastrar(novo);
    expect(resultado).toEqual(criado);
  });

  test("deve atualizar colaborador enviando PUT com matricula e JSON", async () => {
    const atualizado: NovoColaborador = {
      nome: "Bruno Silva",
      salarioBase: 2800,
      tipo_colaborador: "PADRAO",
    };
    const resposta = { matricula: 2, ...atualizado };

    globalThis.fetch = jest.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: jest.fn().mockResolvedValue(resposta),
    } as unknown as Response);

    const resultado = await api.atualizar("2", atualizado);
    expect(resultado).toEqual(resposta);
    expect(globalThis.fetch).toHaveBeenCalledWith(
      "http://localhost:8080/api/folha/colaboradores/2",
      expect.objectContaining({ method: "PUT", body: JSON.stringify(atualizado) })
    );
  });

  test("deve excluir colaborador sem exigir corpo JSON no retorno", async () => {
    globalThis.fetch = jest.fn().mockResolvedValue({
      ok: true,
      status: 204,
      json: jest.fn().mockRejectedValue(new Error("sem corpo")),
    } as unknown as Response);

    await expect(api.excluir("1")).resolves.toBeUndefined();
  });

  test("deve lancar ApiError com mensagem do servidor quando resposta nao for ok", async () => {
    globalThis.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 400,
      json: jest.fn().mockResolvedValue({ message: "Matrícula inválida" }),
    } as unknown as Response);

    await expect(api.colaboradores()).rejects.toThrow(ApiError);
    await expect(api.colaboradores()).rejects.toThrow("Matrícula inválida");
  });

  test("deve manter mensagem padrao quando erro JSON nao contiver campo message", async () => {
    globalThis.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 422,
      json: jest.fn().mockResolvedValue({ erro: "Dados incorretos" }),
    } as unknown as Response);

    await expect(api.colaboradores()).rejects.toThrow(
      "Não foi possível concluir a solicitação (422)."
    );
  });

  test("deve lancar mensagem padrao quando erro HTTP nao tiver JSON", async () => {
    globalThis.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 500,
      json: jest.fn().mockRejectedValue(new Error("invalid json")),
    } as unknown as Response);

    await expect(api.resumo("2026-11")).rejects.toThrow(
      "Não foi possível concluir a solicitação (500)."
    );
  });

  test("deve abortar e lancar ApiError quando a requisicao exceder o tempo limite", async () => {
    jest.useFakeTimers();
    try {
      globalThis.fetch = jest.fn((_url: string, init?: RequestInit) =>
        new Promise((_resolve, reject) => {
          init?.signal?.addEventListener("abort", () => {
            reject(new DOMException("Aborted", "AbortError"));
          });
        })
      ) as unknown as typeof fetch;

      const promessa = expect(api.colaboradores()).rejects.toThrow(
        "A conexão demorou demais. Verifique o backend e tente novamente."
      );
      jest.advanceTimersByTime(12000);
      await promessa;
    } finally {
      jest.useRealTimers();
    }
  });

  test("deve lancar mensagem amigavel quando fetch falhar por conexao", async () => {
    globalThis.fetch = jest.fn().mockRejectedValue(new Error("Network down"));

    await expect(api.detalhada("2026-11")).rejects.toThrow(
      "Não foi possível conectar à API. Confirme se o backend está ativo em localhost:8080 e se o CORS permite localhost:5173."
    );
  });

  test("deve respeitar URL customizada definida em __VITE_API_URL__", async () => {
    const g = globalThis as { __VITE_API_URL__?: string };
    g.__VITE_API_URL__ = "http://localhost:9090/api/folha/";
    try {
      jest.resetModules();
      const { api: customApi } = await import("../api");
      globalThis.fetch = jest.fn().mockResolvedValue({
        ok: true,
        status: 200,
        json: jest.fn().mockResolvedValue([]),
      } as unknown as Response);

      await customApi.colaboradores();
      expect(globalThis.fetch).toHaveBeenCalledWith(
        "http://localhost:9090/api/folha/colaboradores",
        expect.any(Object)
      );
    } finally {
      delete g.__VITE_API_URL__;
      jest.resetModules();
    }
  });
});