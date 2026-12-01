import api from './client'

const CATEGORIAS_BACKEND = [
  { id: 'todo', nome: 'A Fazer', status: 'A_FAZER' },
  { id: 'doing', nome: 'Em Progresso', status: 'FAZENDO' },
  { id: 'done', nome: 'Concluído', status: 'FEITA' },
]

function mapearAtividades(atividades) {
  return {
    categorias: CATEGORIAS_BACKEND.map((categoria) => ({
      id: categoria.id,
      nome: categoria.nome,
      itens: atividades
        .filter((atividade) => (atividade.status ?? 'A_FAZER') === categoria.status)
        .map((atividade) => ({
          ...atividade,
          id: atividade.id_atividade ?? atividade.id,
          titulo: atividade.titulo ?? atividade.tipo_de_atividade,
          tipo: atividade.tipo_de_atividade,
          data: atividade.prazo ?? atividade.data ?? '',
        })),
    })),
  }
}

export function statusDaCategoria(categoriaId) {
  const categoria = CATEGORIAS_BACKEND.find((item) => item.id === categoriaId)
  if (!categoria) throw new Error(`Categoria Kanban inválida: ${categoriaId}`)
  return categoria.status
}

/**
 * Spring: AtividadeController
 *   GET   /api/atividade/listar
 *   POST  /api/atividade/cadastrar
 *   PATCH /api/atividade/{id}/status
 *   DELETE /api/atividade/{id}
 */
export async function buscarKanban() {
  const { data } = await api.get('/atividade/listar')
  return mapearAtividades(data)
}

export async function adicionarItem(categoriaId, texto) {
  await api.post('/atividade/cadastrar', {
    titulo: texto,
    tipo_de_atividade: 'Atividade',
    prazo: new Date().toISOString().slice(0, 10),
    disciplina: 'Geral',
    prioridade: false,
    status: statusDaCategoria(categoriaId),
  })
  return buscarKanban()
}

export async function adicionarEvento(categoriaId, { nome, tipo, data, materiaId = null, duracaoMinutos = null }) {
  await api.post('/atividade/cadastrar', {
    titulo: nome,
    tipo_de_atividade: tipo,
    prazo: data,
    disciplina: 'Geral',
    prioridade: false,
    status: statusDaCategoria(categoriaId),
    materiaId,
    duracaoMinutos,
  })
  return buscarKanban()
}

export async function moverItem(itemId, categoriaDestino) {
  await api.patch(`/atividade/${itemId}/status`, null, { params: { novoStatus: statusDaCategoria(categoriaDestino) } })
  return buscarKanban()
}

export async function removerItem(itemId) {
  await api.delete(`/atividade/${itemId}`)
  return buscarKanban()
}
