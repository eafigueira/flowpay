import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as api from '../api';
import { NewAttendanceForm } from './NewAttendanceForm';

describe('NewAttendanceForm', () => {
  beforeEach(() => {
    vi.spyOn(api, 'fetchSubjects').mockResolvedValue({
      predefined: ['Problemas com cartão', 'Contratação de empréstimo'],
      hint: 'hint',
    });
  });

  it('loads subjects and submits predefined attendance', async () => {
    const user = userEvent.setup();
    const onCreated = vi.fn();
    const createSpy = vi.spyOn(api, 'createAttendance').mockResolvedValue({
      id: '1',
      customerName: 'João',
      subject: 'Problemas com cartão',
      team: 'CARDS',
      status: 'IN_PROGRESS',
      agentId: 'a1',
      createdAt: '',
      startedAt: null,
      completedAt: null,
    });

    render(<NewAttendanceForm onCreated={onCreated} />);

    await waitFor(() =>
      expect(screen.getByRole('option', { name: 'Problemas com cartão' })).toBeInTheDocument(),
    );

    await user.type(screen.getByPlaceholderText('Nome do cliente'), 'João');
    await user.click(screen.getByRole('button', { name: 'Registrar e distribuir' }));

    await waitFor(() => {
      expect(createSpy).toHaveBeenCalledWith('João', 'Problemas com cartão');
      expect(onCreated).toHaveBeenCalled();
      expect(screen.getByText('Atendimento registrado e distribuído.')).toBeInTheDocument();
    });
  });

  it('shows validation message when fields are empty', async () => {
    const user = userEvent.setup();
    render(<NewAttendanceForm onCreated={vi.fn()} />);

    await waitFor(() => expect(api.fetchSubjects).toHaveBeenCalled());

    await user.click(screen.getByRole('button', { name: 'Registrar e distribuir' }));

    expect(screen.getByText('Preencha nome e assunto.')).toBeInTheDocument();
  });

  it('submits custom subject when outro assunto is selected', async () => {
    const user = userEvent.setup();
    const createSpy = vi.spyOn(api, 'createAttendance').mockResolvedValue({
      id: '2',
      customerName: 'Ana',
      subject: 'PIX',
      team: 'OTHER',
      status: 'IN_PROGRESS',
      agentId: 'a2',
      createdAt: '',
      startedAt: null,
      completedAt: null,
    });

    render(<NewAttendanceForm onCreated={vi.fn()} />);

    await waitFor(() => expect(api.fetchSubjects).toHaveBeenCalled());

    await user.type(screen.getByPlaceholderText('Nome do cliente'), 'Ana');
    await user.selectOptions(screen.getByRole('combobox'), '__other__');
    await user.type(screen.getByPlaceholderText('Ex.: Dúvida sobre investimentos'), 'PIX');
    await user.click(screen.getByRole('button', { name: 'Registrar e distribuir' }));

    await waitFor(() => expect(createSpy).toHaveBeenCalledWith('Ana', 'PIX'));
  });
});
