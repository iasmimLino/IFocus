import AsyncStorage from '@react-native-async-storage/async-storage'
import api from './client'

const FOTO_PERFIL_KEY = 'foto_perfil'

function chaveFotoPerfil(perfil = {}) {
  const identificador = perfil.id || perfil.cpf || perfil.email || 'usuario'
  return `${FOTO_PERFIL_KEY}:${encodeURIComponent(String(identificador).toLocaleLowerCase('pt-BR'))}`
}

/**
 * Spring: UsuarioController
 *   GET /api/usuarios/me
 *   PUT /api/usuarios/me
 */
export async function buscarPerfil() {
  const { data } = await api.get('/usuarios/me')
  return data
}

export async function atualizarPerfil(campos) {
  const { data } = await api.put('/usuarios/me', campos)
  return data
}

export async function buscarFotoPerfil(perfil) {
  return AsyncStorage.getItem(chaveFotoPerfil(perfil))
}

export async function salvarFotoPerfil(uri, perfil) {
  const chave = chaveFotoPerfil(perfil)
  if (uri) {
    await AsyncStorage.setItem(chave, uri)
    return uri
  }
  await AsyncStorage.removeItem(chave)
  return null
}
