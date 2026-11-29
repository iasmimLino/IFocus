import AsyncStorage from '@react-native-async-storage/async-storage'
import api from './client'
import { DEV_AUTH_BYPASS, USE_MOCK } from './config'
import { loadDb, saveDb, delay } from './mock'

const LOCAL_PREFS_KEY = 'ifocus:notification-preferences:dev'

function endpointAusenteNoDesenvolvimento(erro) {
  return DEV_AUTH_BYPASS && erro?.response?.status === 404
}

async function lerPreferenciasLocais() {
  const armazenadas = await AsyncStorage.getItem(LOCAL_PREFS_KEY)
  return armazenadas ? JSON.parse(armazenadas) : {}
}

/**
 * Spring: NotificacaoController
 *   GET /api/notificacoes
 *   PUT /api/notificacoes/config
 */
export async function listarNotificacoes() {
  if (USE_MOCK) {
    await delay()
    const db = await loadDb()
    return db.notificacoes
  }
  try {
    const { data } = await api.get('/notificacoes')
    return data
  } catch (erro) {
    if (endpointAusenteNoDesenvolvimento(erro)) return []
    throw erro
  }
}

export async function salvarPreferencias(prefs) {
  if (USE_MOCK) {
    await delay()
    const db = await loadDb()
    db.preferenciasNotificacao = prefs
    await saveDb(db)
    return db.preferenciasNotificacao
  }
  try {
    const { data } = await api.put('/notificacoes/config', prefs)
    return data
  } catch (erro) {
    if (!endpointAusenteNoDesenvolvimento(erro)) throw erro
    const preferencias = { ...prefs }
    delete preferencias.localOnly
    await AsyncStorage.setItem(LOCAL_PREFS_KEY, JSON.stringify(preferencias))
    return { ...preferencias, localOnly: true }
  }
}

export async function buscarPreferencias() {
  if (USE_MOCK) {
    await delay()
    const db = await loadDb()
    return db.preferenciasNotificacao
  }
  try {
    const { data } = await api.get('/notificacoes/config')
    return data
  } catch (erro) {
    if (!endpointAusenteNoDesenvolvimento(erro)) throw erro
    return { ...(await lerPreferenciasLocais()), localOnly: true }
  }
}
