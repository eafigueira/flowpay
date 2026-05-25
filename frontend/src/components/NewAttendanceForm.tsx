import { FormEvent, useEffect, useState } from 'react';
import { createAttendance, fetchSubjects } from '../api';

interface Props {
  onCreated: () => void;
}

export function NewAttendanceForm({ onCreated }: Props) {
  const [customerName, setCustomerName] = useState('');
  const [subject, setSubject] = useState('');
  const [customSubject, setCustomSubject] = useState('');
  const [predefined, setPredefined] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    fetchSubjects().then((data) => {
      setPredefined(data.predefined);
      setSubject(data.predefined[0] ?? '');
    });
  }, []);

  const isOther = subject === '__other__';
  const finalSubject = isOther ? customSubject.trim() : subject;

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!customerName.trim() || !finalSubject) {
      setMessage('Preencha nome e assunto.');
      return;
    }
    setLoading(true);
    setMessage(null);
    try {
      await createAttendance(customerName.trim(), finalSubject);
      setCustomerName('');
      setCustomSubject('');
      setMessage('Atendimento registrado e distribuído.');
      onCreated();
    } catch (err) {
      setMessage(err instanceof Error ? err.message : 'Erro ao registrar');
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="panel form-panel">
      <h2>Novo atendimento</h2>
      <form onSubmit={handleSubmit}>
        <label>
          Cliente
          <input
            value={customerName}
            onChange={(e) => setCustomerName(e.target.value)}
            placeholder="Nome do cliente"
          />
        </label>
        <label>
          Assunto
          <select value={subject} onChange={(e) => setSubject(e.target.value)}>
            {predefined.map((s) => (
              <option key={s} value={s}>
                {s}
              </option>
            ))}
            <option value="__other__">Outro assunto</option>
          </select>
        </label>
        {isOther && (
          <label>
            Descreva o assunto
            <input
              value={customSubject}
              onChange={(e) => setCustomSubject(e.target.value)}
              placeholder="Ex.: Dúvida sobre investimentos"
            />
          </label>
        )}
        <button type="submit" disabled={loading}>
          {loading ? 'Registrando…' : 'Registrar e distribuir'}
        </button>
      </form>
      {message && <p className="form-message">{message}</p>}
    </section>
  );
}
