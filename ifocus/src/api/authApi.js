import AsyncStorage from '@react-native-async-storage/async-storage'
import * as SecureStore from 'expo-secure-store'
import api from './client'

const TOKEN_KEY = 'token'
const LEGACY_KEYS = ['token', 'authRole']

function mensagemErroApi(error, fallback) {
  const mensagemServidor = error.response?.data?.detail || error.response?.data?.message
  if (mensagemServidor) return mensagemServidor
  if (error.response?.status === 503) {
    return 'O serviço de envio de e-mail está indisponível. A recuperação não foi enviada; configure o serviço e tente novamente.'
  }
  if (error.response) return fallback
  if (error.request) {
    return 'Não foi possível conectar ao servidor. Verifique se o backend está ativo e se o endereço da API está correto.'
  }
  return error.message || fallback
}

async function salvarSessao(data) {
  if (!data?.token) {
    throw new Error('O servidor não retornou uma sessão válida.')
  }
  await SecureStore.setItemAsync(TOKEN_KEY, data.token)
  return data
}

async function migrarTokenLegado() {
  const tokenProtegido = await SecureStore.getItemAsync(TOKEN_KEY)
  const tokenAntigo = await AsyncStorage.getItem(TOKEN_KEY)

  if (!tokenProtegido && tokenAntigo && tokenAntigo !== 'demo-token') {
    await SecureStore.setItemAsync(TOKEN_KEY, tokenAntigo)
  }
  await AsyncStorage.multiRemove(LEGACY_KEYS)
}

export async function restaurarSessao() {
  await migrarTokenLegado()
  const token = await SecureStore.getItemAsync(TOKEN_KEY)
  if (!token) return null

  try {
    await api.get('/auth/me')
    return { authenticated: true }
  } catch (error) {
    if (error.response?.status === 401) return null
    throw new Error(mensagemErroApi(error, 'Não foi possível validar a sessão.'))
  }
}

export async function login(emailOuCpf, senha) {
  try {
    const { data } = await api.post('/auth/login', {
      emailOuCpf: emailOuCpf.trim(),
      senha,
    })
    return await salvarSessao(data)
  } catch (error) {
    throw new Error(mensagemErroApi(error, 'E-mail/CPF ou senha incorretos.'))
  }
}

export async function loginAdmin(loginUsuario, senha) {
  try {
    const { data } = await api.post('/user_admin/login', {
      login: loginUsuario.trim(),
      senha,
    })
    return await salvarSessao(data)
  } catch (error) {
    throw new Error(mensagemErroApi(error, 'Login ou senha de administrador incorretos.'))
  }
}

export async function register({ nomeCompleto, email, senha, cpf = '', pais = 'Brasil', cidade = '' }) {
  try {
    const { data } = await api.post('/auth/register', {
      nomeCompleto: nomeCompleto.trim(),
      email: email.trim().toLowerCase(),
      senha,
      cpf,
      pais,
      cidade,
    })
    return await salvarSessao(data)
  } catch (error) {
    const codigo = error.response?.data?.code || error.response?.data?.error
    const mensagemServidor = error.response?.data?.detail || error.response?.data?.message || ''
    if (error.response?.status === 409 || codigo === 'EMAIL_ALREADY_EXISTS'
        || /e-?mail.*(cadastrad|exist)|already exists|duplicate/i.test(mensagemServidor)) {
      throw new Error('Este e-mail já está cadastrado.')
    }
    throw new Error(mensagemErroApi(error, 'Não foi possível criar a conta.'))
  }
}

export async function solicitarRecuperacaoSenha(email) {
  try {
    await api.post('/auth/password-reset/request', { email: email.trim().toLowerCase() })
  } catch (error) {
    throw new Error(mensagemErroApi(error, 'Não foi possível solicitar a recuperação de senha.'))
  }
}

export async function redefinirSenha(token, senha) {
  try {
    await api.post('/auth/password-reset/confirm', { token: token.trim(), senha })
  } catch (error) {
    throw new Error(mensagemErroApi(error, 'Código inválido ou expirado, ou senha fora dos requisitos.'))
  }
}

export async function alterarSenha(senhaAtual, novaSenha) {
  try {
    await api.post('/auth/password/change', { senhaAtual, novaSenha })
  } catch (error) {
    throw new Error(mensagemErroApi(error, 'Não foi possível alterar a senha. Confira a senha atual e tente novamente.'))
  }
}

export async function logout() {
  try {
    if (await SecureStore.getItemAsync(TOKEN_KEY)) {
      await api.post('/auth/logout')
    }
  } catch (error) {
    if (error.response?.status !== 401) {
      throw new Error(mensagemErroApi(error, 'A sessão foi encerrada neste dispositivo, mas não foi possível invalidá-la no servidor.'))
    }
  } finally {
    await SecureStore.deleteItemAsync(TOKEN_KEY)
    await AsyncStorage.multiRemove(LEGACY_KEYS)
  }
}
