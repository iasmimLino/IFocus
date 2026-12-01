import api from './client'

export async function buscarEstatisticas(periodo) {
  const { data } = await api.get('/estatisticas', { params: { periodo } })
  return data
}
