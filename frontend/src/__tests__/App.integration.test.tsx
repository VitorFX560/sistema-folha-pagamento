import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';
import { api } from '../api';
import type { Colaborador, ItemFolha } from '../types';

describe('Integracao entre componentes React (App + Formularios + Listagem + Relatorios)', () => {
  beforeEach(() => {
    jest.restoreAllMocks();
    window.scrollTo = jest.fn();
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

    // Alterna para COMISSIONADO e valida renderizacao dos campos especificos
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

    // Valida integracao com a rota /colaboradores e exibicao na tabela
    expect(await screen.findByText('Bruno Comissionado')).toBeInTheDocument();
    expect(colaboradoresSpy).toHaveBeenCalled();
  });

  test('deve navegar para Relatorios e integrar resumo consolidado com detalhamento por categoria', async () => {
    jest.spyOn(api, 'colaboradores').mockResolvedValue([]);

    jest.spyOn(api, 'resumo').mockResolvedValue({
      totalColaboradores: 3,
      valorTotal: 7850,
    } as unknown as { quantidadeColaboradores: number; valorTotalFolha: number });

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
  });
});