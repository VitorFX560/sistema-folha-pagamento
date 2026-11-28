import { ApiError, api } from "../api";
import type { NovoColaborador } from "../types";

describe("Camada de API do frontend (src/api.ts)", () => {
  const originalFetch = global.fetch;

  beforeEach(() => {
    jest.clearAllMocks();
  });

  afterAll(() => {
    global.fetch = originalFetch;
  });

  test("deve buscar lista de colaboradores com sucesso", async () => {
    const mockLista = [
      { matricula: 1, nome: "Ana", salarioBase: 3000, tipo_colaborador: "PADRAO" as const },
    ];
    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: jest.fn().mockResolvedValue(mockLista),
    } as unknown as Response);

    const resultado = await api.colaboradores();
    expect(resultado).toEqual(mockLista);
    expect(global.fetch).toHaveBeenCalledTimes(1);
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

    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      status: 201,
      json: jest.fn().mockResolvedValue(criado),
    } as unknown as Response);

    const resultado = await api.cadastrar(novo);
    expect(resultado).toEqual(criado);
  });

  test("deve excluir colaborador sem exigir corpo JSON no retorno", async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      status: 204,
      json: jest.fn().mockRejectedValue(new Error("sem corpo")),
    } as unknown as Response);

    await expect(api.excluir("1")).resolves.toBeUndefined();
  });

  test("deve lancar ApiError com mensagem do servidor quando resposta nao for ok", async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 400,
      json: jest.fn().mockResolvedValue({ message: "Matrícula inválida" }),
    } as unknown as Response);

    await expect(api.colaboradores()).rejects.toThrow(ApiError);
    await expect(api.colaboradores()).rejects.toThrow("Matrícula inválida");
  });

  test("deve lancar mensagem padrao quando erro HTTP nao tiver JSON", async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 500,
      json: jest.fn().mockRejectedValue(new Error("invalid json")),
    } as unknown as Response);

    await expect(api.resumo("2026-11")).rejects.toThrow(
      "Não foi possível concluir a solicitação (500)."
    );
  });

  test("deve lancar mensagem amigavel quando fetch falhar por conexao", async () => {
    global.fetch = jest.fn().mockRejectedValue(new Error("Network down"));

    await expect(api.detalhada("2026-11")).rejects.toThrow(
      "Não foi possível conectar à API. Confirme se o backend está ativo em localhost:8080 e se o CORS permite localhost:5173."
    );
  });
});
