import '@testing-library/jest-dom';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';
import { api, ApiError, authStorage } from '../api';
import type { Colaborador, ItemFolha } from '../types';

const mockResumo = (totalColaboradores: number, valorTotal: number) =>
  ({ totalColaboradores, valorTotal }) as unknown as {
    quantidadeColaboradores: number;
    valorTotalFolha: number;
  };

describe('Integracao e componentes React (App + Dashboard + Colaboradores + Modal + Cadastro + Folha + Relatorios)', () => {
  const originalFetch = globalThis.fetch;

  beforeEach(() => {
    jest.restoreAllMocks();
    authStorage.set({
      token: 'token-teste-jwt',
      nome: 'Administrador',
      email: 'admin@empresa.com',
      role: 'ADMIN',
    });
    window.scrollTo = jest.fn();
    window.print = jest.fn();
    window.confirm = jest.fn().mockReturnValue(true);
  });

  afterAll(() => {
    authStorage.clear();
    globalThis.fetch = originalFetch;
  });

  test('deve renderizar Dashboard, interagir com menu lateral/mobile e atualizar dados', async () => {
    const resumoSpy = jest.spyOn(api, 'resumo').mockResolvedValue(mockResumo(3, 7850));
    const detalhadaSpy = jest.spyOn(api, 'detalhada').mockResolvedValue([
      { matricula: 501, nome: 'Carla', tipoColaborador: 'PADRAO', salarioBase: 3000, salarioFinal: 3000 },
      { matricula: 502, nome: 'Bruno', tipoColaborador: 'COMISSIONADO', salarioBase: 2000, salarioFinal: 2500 },
      { matricula: 503, nome: 'Ana', tipoColaborador: 'PRODUCAO', salarioBase: 1500, salarioFinal: 2350 },
    ]);

    render(
      <MemoryRouter initialEntries={['/']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText('Carla')).toBeInTheDocument();
    expect(screen.getAllByText(/7\.850,00/).length).toBeGreaterThan(0);

    // Menu mobile abrir/fechar e recolher/expandir sidebar
    fireEvent.click(screen.getByRole('button', { name: /Abrir menu/i }));
    fireEvent.click(screen.getByRole('button', { name: /Fechar menu/i }));
    fireEvent.click(screen.getByRole('button', { name: /Recolher menu/i }));
    fireEvent.click(screen.getByRole('button', { name: /Expandir menu/i }));

    // Atualizar dados do painel
    fireEvent.click(screen.getByRole('button', { name: /Atualizar dados/i }));
    await waitFor(() => {
      expect(resumoSpy).toHaveBeenCalledTimes(2);
      expect(detalhadaSpy).toHaveBeenCalledTimes(2);
    });

    // Atalho do card lateral para Folha
    fireEvent.click(screen.getByRole('button', { name: /Consultar folha/i }));
    expect(await screen.findByText(/Detalhamento individual/i)).toBeInTheDocument();
  });

  test('deve exibir estados vazio e de erro com retry no Dashboard', async () => {
    jest.spyOn(api, 'resumo').mockResolvedValueOnce(mockResumo(0, 0));
    jest.spyOn(api, 'detalhada').mockResolvedValueOnce([]);

    const { unmount } = render(
      <MemoryRouter initialEntries={['/']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText(/Sua folha começa aqui/i)).toBeInTheDocument();
    unmount();
    jest.restoreAllMocks();

    const resumoErr = jest
      .spyOn(api, 'resumo')
      .mockRejectedValueOnce(new ApiError('Backend indisponível', 503))
      .mockResolvedValueOnce(mockResumo(0, 0));
    jest
      .spyOn(api, 'detalhada')
      .mockRejectedValueOnce(new Error('Falha genérica'))
      .mockResolvedValueOnce([]);

    render(
      <MemoryRouter initialEntries={['/']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText(/Backend indisponível/i)).toBeInTheDocument();
    expect(screen.getByText(/Dados de categoria indisponíveis/i)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /Tentar novamente/i }));
    await waitFor(() => expect(resumoErr).toHaveBeenCalledTimes(2));
  });

  test('deve buscar, filtrar, visualizar, editar e excluir colaboradores no DetailsModal', async () => {
    const lista: Colaborador[] = [
      { matricula: 501, nome: 'Carla Padrao', salarioBase: 3000, tipo_colaborador: 'PADRAO' },
      {
        matricula: 502,
        nome: 'Bruno Comissionado',
        salarioBase: 2000,
        tipo_colaborador: 'COMISSIONADO',
        valorVendas: 10000,
        percentualComissao: 5,
      },
      {
        matricula: 503,
        nome: 'Ana Producao',
        salarioBase: 1500,
        tipo_colaborador: 'PRODUCAO',
        quantidadeProduzida: 40,
        valorPorUnidade: 20,
      },
    ];

    const colabSpy = jest.spyOn(api, 'colaboradores').mockResolvedValue(lista);
    jest.spyOn(api, 'detalhada').mockResolvedValue([
      { matricula: 502, nome: 'Bruno Comissionado', tipoColaborador: 'COMISSIONADO', salarioBase: 2000, salarioFinal: 2500 },
      { matricula: 503, nome: 'Ana Producao', tipoColaborador: 'PRODUCAO', salarioBase: 1500, salarioFinal: 2300 },
    ]);

    render(
      <MemoryRouter initialEntries={['/colaboradores']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText('Carla Padrao')).toBeInTheDocument();
    expect(screen.getByText('Bruno Comissionado')).toBeInTheDocument();
    expect(screen.getByText('Ana Producao')).toBeInTheDocument();

    // Atualizar listagem
    fireEvent.click(screen.getByRole('button', { name: /Atualizar colaboradores/i }));
    await waitFor(() => expect(colabSpy).toHaveBeenCalledTimes(2));

    // Busca sem resultado e filtro por tipo
    const busca = screen.getByLabelText(/Buscar colaborador/i);
    fireEvent.change(busca, { target: { value: 'Inexistente' } });
    expect(screen.getByText(/Nenhum resultado encontrado/i)).toBeInTheDocument();

    fireEvent.change(busca, { target: { value: '' } });
    fireEvent.change(screen.getByLabelText(/Filtrar por tipo/i), { target: { value: 'PRODUCAO' } });
    expect(screen.getByText('Ana Producao')).toBeInTheDocument();
    expect(screen.queryByText('Carla Padrao')).not.toBeInTheDocument();

    // Abre modal de colaborador de PRODUCAO e fecha com Escape
    fireEvent.click(screen.getByRole('button', { name: /Visualizar/i }));
    expect(await screen.findByText(/Detalhes do colaborador/i)).toBeInTheDocument();
    expect(screen.getByText(/Quantidade produzida/i)).toBeInTheDocument();
    fireEvent.keyDown(window, { key: 'Escape' });
    await waitFor(() => expect(screen.queryByText(/Detalhes do colaborador/i)).not.toBeInTheDocument());

    // Filtra por COMISSIONADO e abre modal para editar e excluir
    fireEvent.change(screen.getByLabelText(/Filtrar por tipo/i), { target: { value: 'COMISSIONADO' } });
    fireEvent.click(screen.getByRole('button', { name: /Visualizar/i }));
    expect(await screen.findByText(/Valor das vendas/i)).toBeInTheDocument();

    // Entra no modo de edicao e valida campo obrigatorio vazio
    fireEvent.click(screen.getByRole('button', { name: /Editar/i }));
    const nomeInput = screen.getByPlaceholderText(/Nome completo/i);
    fireEvent.change(nomeInput, { target: { value: '' } });
    fireEvent.click(screen.getByRole('button', { name: /Salvar alterações/i }));
    expect(await screen.findByText(/Preencha os campos obrigatórios/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: /Fechar notificação/i }));

    // Altera tipo no select (PRODUCAO -> PADRAO -> COMISSIONADO) e testa falha e sucesso no PUT
    fireEvent.change(nomeInput, { target: { value: 'Bruno Editado' } });
    const tipoEdit = screen.getByLabelText(/Tipo de remuneração/i);
    fireEvent.change(tipoEdit, { target: { value: 'PRODUCAO' } });
    fireEvent.change(screen.getByLabelText(/Quantidade produzida/i), { target: { value: '10' } });
    fireEvent.change(screen.getByLabelText(/Valor por unidade/i), { target: { value: '15' } });

    globalThis.fetch = jest.fn().mockResolvedValueOnce({ ok: false } as unknown as Response);
    fireEvent.click(screen.getByRole('button', { name: /Salvar alterações/i }));
    expect(await screen.findByText(/Erro ao atualizar os dados/i)).toBeInTheDocument();

    fireEvent.change(tipoEdit, { target: { value: 'PADRAO' } });
    fireEvent.change(screen.getByLabelText(/Salário base/i), { target: { value: '3100' } });
    globalThis.fetch = jest.fn().mockResolvedValueOnce({
      ok: true,
      json: async () => ({}),
    } as unknown as Response);
    fireEvent.click(screen.getByRole('button', { name: /Salvar alterações/i }));
    expect(await screen.findByText(/Dados atualizados com sucesso/i)).toBeInTheDocument();

    // Entra e cancela edicao
    fireEvent.click(screen.getByRole('button', { name: /Editar/i }));
    fireEvent.click(screen.getByRole('button', { name: /Cancelar/i }));

    // Excluir: cancelado no confirm, depois erro no DELETE, depois sucesso no DELETE
    (window.confirm as jest.Mock).mockReturnValueOnce(false);
    fireEvent.click(screen.getByRole('button', { name: /Excluir/i }));

    (window.confirm as jest.Mock).mockReturnValueOnce(true);
    globalThis.fetch = jest.fn().mockResolvedValueOnce({ ok: false } as unknown as Response);
    fireEvent.click(screen.getByRole('button', { name: /Excluir/i }));
    expect(await screen.findByText(/Erro ao excluir colaborador/i)).toBeInTheDocument();

    (window.confirm as jest.Mock).mockReturnValueOnce(true);
    globalThis.fetch = jest.fn().mockResolvedValueOnce({ ok: true, status: 204 } as unknown as Response);
    fireEvent.click(screen.getByRole('button', { name: /Excluir/i }));
    expect(await screen.findByText(/Colaborador excluído com sucesso/i)).toBeInTheDocument();
  });

  test('deve cadastrar colaborador comissionado no formulario dinamico e exibir na listagem apos redirecionar', async () => {
    const listaAtualizada: Colaborador[] = [
      {
        matricula: 502,
        nome: 'Bruno Comissionado',
        salarioBase: 2000,
        tipo_colaborador: 'COMISSIONADO',
        valorVendas: 10000,
        percentualComissao: 5,
      },
    ];

    const cadastrarSpy = jest.spyOn(api, 'cadastrar').mockResolvedValue(listaAtualizada[0]);
    const colaboradoresSpy = jest.spyOn(api, 'colaboradores').mockResolvedValue(listaAtualizada);

    render(
      <MemoryRouter initialEntries={['/colaboradores/novo']}>
        <App />
      </MemoryRouter>
    );

    fireEvent.change(screen.getByLabelText(/Matrícula/i), { target: { value: '502' } });
    fireEvent.change(screen.getByLabelText(/Nome completo/i), { target: { value: 'Bruno Comissionado' } });
    fireEvent.change(screen.getByLabelText(/Salário base/i), { target: { value: '2000' } });

    fireEvent.change(screen.getByLabelText(/Tipo de colaborador/i), {
      target: { value: 'COMISSIONADO' },
    });

    const inputVendas = await screen.findByLabelText(/Valor das vendas/i);
    const inputComissao = await screen.findByLabelText(/Percentual de comissão/i);

    fireEvent.change(inputVendas, { target: { value: '10000' } });
    fireEvent.change(inputComissao, { target: { value: '5' } });

    fireEvent.click(screen.getByRole('button', { name: /Cadastrar colaborador/i }));

    await waitFor(() => {
      expect(cadastrarSpy).toHaveBeenCalledTimes(1);
    });

    expect(await screen.findByText('Bruno Comissionado')).toBeInTheDocument();
    expect(colaboradoresSpy).toHaveBeenCalled();
  });

  test('deve validar campos obrigatorios, quantidade inteira em PRODUCAO, erros da API e botao cancelar', async () => {
    jest.spyOn(api, 'colaboradores').mockResolvedValue([]);
    const cadastrarSpy = jest
      .spyOn(api, 'cadastrar')
      .mockRejectedValueOnce(new ApiError('Matrícula já cadastrada', 400))
      .mockRejectedValueOnce(new Error('Falha inesperada'))
      .mockResolvedValueOnce({
        matricula: 505,
        nome: 'Lucas Producao',
        salarioBase: 1800,
        tipo_colaborador: 'PRODUCAO',
        quantidadeProduzida: 20,
        valorPorUnidade: 12.5,
      });

    render(
      <MemoryRouter initialEntries={['/colaboradores/novo']}>
        <App />
      </MemoryRouter>
    );

    // Envio vazio bloqueado pela validacao
    fireEvent.click(screen.getByRole('button', { name: /Cadastrar colaborador/i }));
    expect(screen.getByText(/Informe a matrícula do colaborador/i)).toBeInTheDocument();
    expect(screen.getByText(/Informe o nome do colaborador/i)).toBeInTheDocument();
    expect(screen.getByText(/Informe um salário base igual ou maior que zero/i)).toBeInTheDocument();

    // Tipo PRODUCAO com quantidade decimal invalida
    fireEvent.change(screen.getByLabelText(/Matrícula/i), { target: { value: '505' } });
    fireEvent.change(screen.getByLabelText(/Nome completo/i), { target: { value: 'Lucas Producao' } });
    fireEvent.change(screen.getByLabelText(/Salário base/i), { target: { value: '1800' } });
    fireEvent.change(screen.getByLabelText(/Tipo de colaborador/i), { target: { value: 'PRODUCAO' } });

    fireEvent.change(await screen.findByLabelText(/Quantidade produzida/i), { target: { value: '10.5' } });
    fireEvent.change(screen.getByLabelText(/Valor por unidade/i), { target: { value: '12,50' } });
    fireEvent.click(screen.getByRole('button', { name: /Cadastrar colaborador/i }));
    expect(screen.getByText(/Informe uma quantidade inteira/i)).toBeInTheDocument();

    // Corrige quantidade e testa erro ApiError, erro generico e sucesso
    fireEvent.change(screen.getByLabelText(/Quantidade produzida/i), { target: { value: '20' } });
    fireEvent.click(screen.getByRole('button', { name: /Cadastrar colaborador/i }));
    expect(await screen.findByText(/Matrícula já cadastrada/i)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /Cadastrar colaborador/i }));
    expect(await screen.findByText(/Não foi possível cadastrar o colaborador/i)).toBeInTheDocument();

    // Botao cancelar volta para listagem
    fireEvent.click(screen.getByRole('button', { name: /Cancelar/i }));
    expect(await screen.findByText(/Nenhum colaborador cadastrado/i)).toBeInTheDocument();
    expect(cadastrarSpy).toHaveBeenCalledTimes(2);
  });

  test('deve renderizar Folha com filtro de periodo, impressao, atualizacao e estados vazio/erro', async () => {
    const detalhadaSpy = jest.spyOn(api, 'detalhada').mockResolvedValue([
      { matricula: 501, nome: 'Carla', tipoColaborador: 'PADRAO', salarioBase: 3000, salarioFinal: 3000 },
    ]);
    const resumoSpy = jest.spyOn(api, 'resumo').mockResolvedValue(mockResumo(1, 3000));

    const { container, unmount } = render(
      <MemoryRouter initialEntries={['/folha']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText('Carla')).toBeInTheDocument();
    const monthInput = container.querySelector('input[type="month"]') as HTMLInputElement;
    fireEvent.change(monthInput, { target: { value: '2026-10' } });
    await waitFor(() => expect(detalhadaSpy).toHaveBeenCalledWith('10/2026'));

    fireEvent.click(screen.getByRole('button', { name: /Imprimir/i }));
    expect(window.print).toHaveBeenCalledTimes(1);

    fireEvent.click(screen.getByRole('button', { name: /Atualizar/i }));
    await waitFor(() => expect(resumoSpy).toHaveBeenCalledTimes(3));
    unmount();
    jest.restoreAllMocks();

    // Estado de erro e vazio na tela Folha
    jest
      .spyOn(api, 'detalhada')
      .mockRejectedValueOnce(new ApiError('Erro ao calcular folha', 500))
      .mockResolvedValueOnce([]);
    jest
      .spyOn(api, 'resumo')
      .mockRejectedValueOnce(new ApiError('Erro no resumo', 500))
      .mockResolvedValueOnce(mockResumo(0, 0));

    render(
      <MemoryRouter initialEntries={['/folha']}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText(/Erro ao calcular folha/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: /Tentar novamente/i }));
    expect(await screen.findByText(/Folha sem colaboradores/i)).toBeInTheDocument();
  });

  test('deve navegar para Relatorios, integrar resumo consolidado e tratar erro/atualizacao', async () => {
    jest.spyOn(api, 'colaboradores').mockResolvedValue([]);

    const resumoSpy = jest.spyOn(api, 'resumo').mockResolvedValue(mockResumo(3, 7850));

    const itensDetalhados: ItemFolha[] = [
      { matricula: 501, nome: 'Carla', tipoColaborador: 'PADRAO', salarioBase: 3000, salarioFinal: 3000 },
      { matricula: 502, nome: 'Bruno', tipoColaborador: 'COMISSIONADO', salarioBase: 2000, salarioFinal: 2500 },
      { matricula: 503, nome: 'Ana', tipoColaborador: 'PRODUCAO', salarioBase: 1500, salarioFinal: 2350 },
    ];
    jest.spyOn(api, 'detalhada').mockResolvedValue(itensDetalhados);

    render(
      <MemoryRouter initialEntries={['/colaboradores']}>
        <App />
      </MemoryRouter>
    );

    const linksRelatorios = screen.getAllByRole('link', { name: /Relatórios/i });
    fireEvent.click(linksRelatorios[0]);

    expect(await screen.findByRole('heading', { name: /Relatórios/i })).toBeInTheDocument();
    expect(await screen.findByText(/7\.850,00/)).toBeInTheDocument();
    expect(screen.getByText(/Colaboradores por categoria/i)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /Atualizar/i }));
    await waitFor(() => expect(resumoSpy).toHaveBeenCalledTimes(2));
  });
});