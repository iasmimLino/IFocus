import api from './client'

export async function buscarConfig() {
  const { data } = await api.get('/sessoes/config')
  return data
}

export async function salvarConfig({ tempoFoco, tempoRelaxamento, etapas }) {
  const { data } = await api.put('/sessoes/config', { tempoFoco, tempoRelaxamento, etapas })
  return data
}

export async function iniciarNovaSessao() {
  const { data } = await api.post('/sessoes/nova')
  return data
}

export async function registrarEstudo({
  tipo,
  materiaId = null,
  atividadeId = null,
  duracaoPlanejadaSegundos,
  duracaoConcluidaSegundos,
  clientKey,
}) {
  const { data } = await api.post('/sessoes/estudos', {
    tipo,
    materiaId,
    atividadeId,
    duracaoPlanejadaSegundos,
    duracaoConcluidaSegundos,
    clientKey,
  })
  return data
}
