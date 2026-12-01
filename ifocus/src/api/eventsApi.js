import api from './client'
import { buscarKanban, removerItem, statusDaCategoria } from './kanbanApi'

function normalizarEvento(evento) {
  return {
    ...evento,
    id: evento.id ?? evento.id_evento,
    titulo: evento.titulo ?? evento.nome,
    data: typeof evento.data === 'string' ? evento.data.slice(0, 10) : evento.data,
    categoria: evento.categoria ?? 'Pessoal',
  }
}

function eventoParaApi(evento) {
  const { id, id_evento, titulo, origem, kanbanItemId, statusKanban, ...campos } = evento
  return {
    ...campos,
    nome: evento.titulo ?? evento.nome,
    prioridade: evento.prioridade ?? false,
  }
}

function mapearItensKanban(kanban, dataFiltro) {
  return (kanban?.categorias ?? []).flatMap((categoria) => (categoria.itens ?? [])
    .filter((item) => typeof item !== 'string' && item.data && (!dataFiltro || item.data === dataFiltro))
    .map((item) => ({
      ...item,
      id: `kanban:${item.id}`,
      kanbanItemId: item.id,
      origem: 'kanban',
      statusKanban: categoria.nome,
      categoria: 'Escola',
      titulo: item.titulo ?? item.texto,
    })))
}

/**
 * Spring: EventoController
 *   GET    /api/eventos
 *   POST   /api/eventos
 *   PUT    /api/eventos/{id}
 *   DELETE /api/eventos/{id}
 *
 * Spring: TurmaController
 *   GET /api/turma                                   -> dados da turma (nome etc.)
 *   GET /api/turma/eventos?data=2024-02-20            -> eventos da turma no dia
 *   GET /api/turma/eventos/mes?ano=2024&mes=2         -> todas as datas do mês com evento da turma
 */
export async function listarEventos(data) {
  const [{ data: eventos }, kanban] = await Promise.all([
    api.get('/eventos', { params: { data } }),
    buscarKanban(),
  ])
  return [
    ...eventos.map(normalizarEvento).filter((evento) => !data || evento.data === data),
    ...mapearItensKanban(kanban, data),
  ]
}

// Retorna o conjunto de dias (YYYY-MM-DD) do mês que têm pelo menos um
// evento pessoal — usado para destacar dias no calendário mensal.
export async function listarDiasComEventos(prefixoMes) {
  const [{ data: eventos }, kanban] = await Promise.all([
    api.get('/eventos'),
    buscarKanban(),
  ])
  const diasEventos = eventos.map(normalizarEvento)
    .filter((evento) => evento.data.startsWith(prefixoMes))
    .map((evento) => evento.data)
  const diasKanban = mapearItensKanban(kanban).filter((evento) => evento.data.startsWith(prefixoMes)).map((evento) => evento.data)
  return [...new Set([...diasEventos, ...diasKanban])]
}

export async function criarEvento(evento) {
  const { data } = await api.post('/eventos', eventoParaApi(evento))
  return normalizarEvento(data)
}

export async function listarEventosCronograma() {
  const { data } = await api.get('/eventos')
  return data.map(normalizarEvento)
}

export async function editarEvento(id, evento) {
  const { data } = await api.put(`/eventos/${id}`, eventoParaApi(evento))
  return normalizarEvento(data)
}

export async function moverEventoKanban(id, categoriaId) {
  const { data } = await api.patch(`/eventos/${id}/status`, null, {
    params: { novoStatus: statusDaCategoria(categoriaId) },
  })
  return normalizarEvento(data)
}

export async function removerEvento(id) {
  if (typeof id === 'string' && id.startsWith('kanban:')) {
    await removerItem(id.slice('kanban:'.length))
    return true
  }
  await api.delete(`/eventos/${id}`)
  return true
}

// ---------- Turma (calendário da turma/classe) ----------

export async function buscarTurma() {
  const { data } = await api.get('/turma')
  return data
}

export async function listarEventosTurma(data) {
  const { data: res } = await api.get('/turma/eventos', { params: { data } })
  return res.map(normalizarEvento)
}

export async function listarDiasComEventosTurma(prefixoMes) {
  const [ano, mes] = prefixoMes.split('-').map(Number)
  const { data } = await api.get('/turma/eventos/mes', { params: { ano, mes } })
  return data
}
