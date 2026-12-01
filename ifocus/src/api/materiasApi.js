import api from './client'

function normalizarMateria(materia) {
  const id = materia.id ?? materia.materiaId ?? materia.id_materia
  if (id == null || !materia.nome) {
    throw new Error('O servidor retornou uma matéria inválida.')
  }
  return { ...materia, id, nome: materia.nome }
}

function mensagemErroMateria(error, fallback) {
  if (error.response?.status === 409) return 'Essa matéria já está cadastrada.'
  const mensagem = error.response?.data?.detail || error.response?.data?.message
  if (mensagem) return mensagem
  if (error.response) return fallback
  if (error.request) {
    return 'Não foi possível conectar ao servidor. Verifique se o backend está ativo.'
  }
  return error.message || fallback
}

export async function listarMaterias() {
  try {
    const { data } = await api.get('/materias')
    if (!Array.isArray(data)) throw new Error('O servidor retornou uma lista de matérias inválida.')
    return data.map(normalizarMateria)
  } catch (error) {
    throw new Error(mensagemErroMateria(error, 'Não foi possível carregar as matérias.'))
  }
}

export async function criarMateria(nome) {
  const nomeNormalizado = nome.trim()
  if (!nomeNormalizado) throw new Error('Informe o nome da matéria.')

  try {
    const { data } = await api.post('/materias', { nome: nomeNormalizado })
    return normalizarMateria(data)
  } catch (error) {
    throw new Error(mensagemErroMateria(error, 'Não foi possível cadastrar a matéria.'))
  }
}