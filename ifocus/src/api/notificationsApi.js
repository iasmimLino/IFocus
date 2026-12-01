import api from './client'

/**
 * Spring: NotificationsController
 *   GET /api/notificacoes
 *   PUT /api/notificacoes/config
 */
export async function listarNotificacoes() {
  const { data } = await api.get('/notificacoes')
  return data
}

export async function salvarPreferencias(prefs) {
  const { data } = await api.put('/notificacoes/config', prefs)
  return data
}

export async function buscarPreferencias() {
  const { data } = await api.get('/notificacoes/config')
  return data
}
