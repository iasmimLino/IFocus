import { useCallback, useState } from 'react'
import { useFocusEffect } from '@react-navigation/native'
import { View, Text, TouchableOpacity, StyleSheet, ScrollView, Alert, Modal, TextInput } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import { buscarKanban, adicionarEvento, moverItem, removerItem } from '../api/kanbanApi'
import { listarEventosCronograma, removerEvento } from '../api/eventsApi'
import { listarMaterias } from '../api/materiasApi'
import Header from '../components/Header'
import DatePickerField from '../components/DatePickerField'
import MateriaPicker from '../components/MateriaPicker'
import { colors } from '../theme/colors'

function dataLocalISO(data) {
  return `${data.getFullYear()}-${String(data.getMonth() + 1).padStart(2, '0')}-${String(data.getDate()).padStart(2, '0')}`
}

function formatarData(valor) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(valor || '')) return valor
  const [ano, mes, dia] = valor.split('-').map(Number)
  const data = new Date(ano, mes - 1, dia)
  const hoje = new Date()
  const inicioHoje = new Date(hoje.getFullYear(), hoje.getMonth(), hoje.getDate())
  const diferencaDias = Math.round((data - inicioHoje) / 86400000)
  if (diferencaDias === 0) return 'Hoje'
  if (diferencaDias === 1) return 'Amanhã'
  return new Intl.DateTimeFormat('pt-BR', { weekday: 'short', day: '2-digit', month: '2-digit' })
    .format(data)
    .replace('.', '')
}

function corDaCategoria(nome) {
  const normalizado = nome.toLocaleLowerCase('pt-BR')
  if (/conclu|done|feita/.test(normalizado)) return colors.dark
  if (/progresso|fazendo|doing/.test(normalizado)) return '#76A95F'
  return '#A8D28F'
}

function iconeDaCategoria(nome) {
  const normalizado = nome.toLocaleLowerCase('pt-BR')
  if (/conclu|done|feita/.test(normalizado)) return 'checkmark-circle-outline'
  if (/progresso|fazendo|doing/.test(normalizado)) return 'time-outline'
  return 'list'
}

export default function KanbanScreen({ navigation }) {
  const [board, setBoard] = useState(null)
  const [eventosCronograma, setEventosCronograma] = useState([])
  const [materias, setMaterias] = useState([])
  const [aberta, setAberta] = useState({ todo: true })
  const [mostrarTodas, setMostrarTodas] = useState({})
  const [modalVisivel, setModalVisivel] = useState(false)
  const [nome, setNome] = useState('')
  const [tipo, setTipo] = useState('Atividade')
  const [data, setData] = useState(() => dataLocalISO(new Date()))
  const [materiaId, setMateriaId] = useState('')
  const [duracaoMinutos, setDuracaoMinutos] = useState('')

  useFocusEffect(useCallback(() => {
    let ativo = true
    Promise.all([buscarKanban(), listarMaterias().catch(() => []), listarEventosCronograma().catch(() => [])])
      .then(([kanban, listaMaterias, listaEventosCronograma]) => {
        if (!ativo) return
        setBoard(kanban)
        setMaterias(listaMaterias)
        setEventosCronograma(listaEventosCronograma)
      })
      .catch(() => { if (ativo) Alert.alert('Erro', 'Não foi possível carregar o Kanban.') })
    return () => { ativo = false }
  }, []))

  async function handleAdicionar() {
    if (!nome.trim() || !/^\d{4}-\d{2}-\d{2}$/.test(data)) {
      Alert.alert('Confira os dados', 'Informe o nome do evento e a data no formato AAAA-MM-DD.')
      return
    }
    if (duracaoMinutos && (!Number.isInteger(Number(duracaoMinutos)) || Number(duracaoMinutos) < 1)) {
      Alert.alert('Confira os dados', 'A duração estimada deve ser um número de minutos maior que zero.')
      return
    }
    const categoriaInicial = board.categorias.find((categoria) => /a fazer|to do/i.test(categoria.nome)) ?? board.categorias[0]
    if (!categoriaInicial) {
      Alert.alert('Erro', 'Não há uma categoria disponível para criar o evento.')
      return
    }
    try {
      setBoard(await adicionarEvento(categoriaInicial.id, {
        nome: nome.trim(),
        tipo,
        data,
        materiaId: materiaId || null,
        duracaoMinutos: duracaoMinutos ? Number(duracaoMinutos) : null,
      }))
      setAberta((estado) => ({ ...estado, [categoriaInicial.id]: true }))
      setModalVisivel(false)
      setNome('')
      setData(dataLocalISO(new Date()))
      setTipo('Atividade')
      setMateriaId('')
      setDuracaoMinutos('')
    } catch {
      Alert.alert('Erro', 'Não foi possível adicionar o evento.')
    }
  }

  function abrirModal() {
    setNome('')
    setTipo('Atividade')
    setData(dataLocalISO(new Date()))
    setMateriaId('')
    setDuracaoMinutos('')
    setModalVisivel(true)
  }

  function handleMover(item, categoriaId) {
    if (item.id == null) {
      Alert.alert('Não foi possível mover', 'Este item antigo não tem um identificador no servidor.')
      return
    }
    moverItem(item.id, categoriaId).then(setBoard).catch(() => Alert.alert('Erro', 'Não foi possível alterar o estado.'))
  }

  function abrirAcoes(item, categoria) {
    const indiceAtual = board.categorias.findIndex((itemCategoria) => itemCategoria.id === categoria.id)
    const anterior = board.categorias[indiceAtual - 1]
    const proxima = board.categorias[indiceAtual + 1]
    const acoes = []
    if (item.origem !== 'cronograma' && anterior) {
      acoes.push({ text: `Mover para ${anterior.nome}`, onPress: () => handleMover(item, anterior.id) })
    }
    if (item.origem !== 'cronograma' && proxima) {
      acoes.push({ text: `Mover para ${proxima.nome}`, onPress: () => handleMover(item, proxima.id) })
    }
    acoes.push({ text: 'Cancelar', style: 'cancel' })
    Alert.alert('Ações da tarefa', item.titulo || 'Escolha uma ação', acoes)
  }

  function alternarConclusao(item, categoria) {
    if (item.origem === 'cronograma') {
      Alert.alert('Status do evento', 'Os eventos do Cronograma são gerenciados pela tela Cronograma.')
      return
    }
    const indiceAtual = board.categorias.findIndex((itemCategoria) => itemCategoria.id === categoria.id)
    const concluida = /conclu|done|feita/i.test(categoria.nome)
    const destino = concluida
      ? board.categorias.find((itemCategoria) => /a fazer|to do/i.test(itemCategoria.nome))
      : board.categorias.find((itemCategoria) => /conclu|done|feita/i.test(itemCategoria.nome))
    if (!destino || indiceAtual < 0) return
    handleMover(item, destino.id)
  }

  function handleRemover(item) {
    if (item.origem === 'cronograma' && item.eventoId == null) {
      Alert.alert('Não foi possível excluir', 'Este evento não tem referência ao Cronograma.')
      return
    }
    if (item.origem !== 'cronograma' && item.id == null) {
      Alert.alert('Não foi possível excluir', 'Este item antigo não tem um identificador no servidor.')
      return
    }
    const mensagem = item.origem === 'cronograma'
      ? 'Este evento será removido do Cronograma e do Kanban. Deseja continuar?'
      : 'Deseja excluir este evento?'
    Alert.alert('Excluir evento', mensagem, [
      { text: 'Cancelar', style: 'cancel' },
      {
        text: 'Excluir',
        style: 'destructive',
        onPress: async () => {
          try {
            if (item.origem === 'cronograma') {
              await removerEvento(item.eventoId)
              setEventosCronograma((anteriores) => anteriores.filter((evento) => String(evento.id) !== String(item.eventoId)))
            } else {
              setBoard(await removerItem(item.id))
            }
          } catch {
            Alert.alert('Erro', 'Não foi possível excluir o evento.')
          }
        },
      },
    ])
  }

  if (!board) {
    return (
      <View style={styles.container}>
        <Header navigation={navigation} />
        <Text style={{ padding: 20 }}>Carregando...</Text>
      </View>
    )
  }

  const categoriaEventos = board.categorias.find((categoria) => /a fazer|to do/i.test(categoria.nome)) ?? board.categorias[0]
  const totalItens = board.categorias.reduce((total, categoria) => total + categoria.itens.length, 0)
  const totaisResumo = board.categorias.map((categoria) => ({
    nome: categoria.nome,
    total: categoria.itens.length,
    cor: corDaCategoria(categoria.nome),
  }))

  return (
    <View style={styles.container}>
      <Header navigation={navigation} title="Utilidades" compact />
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View style={styles.titleRow}>
          <View>
            <Text style={styles.eyebrow}>{board.categorias.length} CATEGORIAS</Text>
            <Text style={styles.title}>Método Kanban</Text>
          </View>
          <TouchableOpacity
            style={styles.addTaskIcon}
            onPress={abrirModal}
            accessibilityRole="button"
            accessibilityLabel="Adicionar tarefa ao Kanban"
          >
            <Ionicons name="add" size={20} color={colors.dark} />
          </TouchableOpacity>
        </View>
        <View style={styles.summaryCard}>
          <View style={styles.summaryHeading}>
            <View>
              <Text style={styles.summaryTitle}>Tarefas no quadro</Text>
              <Text style={styles.summarySubtitle}>Distribuição das tarefas</Text>
            </View>
            <View style={styles.totalPill}>
              <Text style={styles.totalText}>{totalItens} {totalItens === 1 ? 'item' : 'itens'}</Text>
            </View>
          </View>
          <View style={styles.distributionBar}>
            {totalItens > 0 && totaisResumo.map((categoria) => categoria.total > 0 && (
              <View
                key={categoria.nome}
                style={{ flex: categoria.total, backgroundColor: categoria.cor }}
              />
            ))}
          </View>
          <View style={styles.summaryLegend}>
            {totaisResumo.map((categoria) => (
              <View key={categoria.nome} style={styles.legendItem}>
                <View style={[styles.legendDot, { backgroundColor: categoria.cor }]} />
                <Text style={styles.legendText}>{categoria.nome}</Text>
                <Text style={styles.legendCount}>{categoria.total}</Text>
              </View>
            ))}
          </View>
        </View>

        {board.categorias.map((cat) => {
          const corCategoria = corDaCategoria(cat.nome)
          const itensCronograma = cat.id === categoriaEventos?.id
            ? eventosCronograma.map((evento) => ({
              ...evento,
              id: `cronograma:${evento.id}`,
              eventoId: evento.id,
              origem: 'cronograma',
              tipo: evento.tipo ?? evento.categoria ?? 'Cronograma',
              duracaoMinutos: evento.duracaoMinutos,
            }))
            : []
          const itens = [...cat.itens, ...itensCronograma]
          const expandida = Boolean(aberta[cat.id])
          const limiteItens = mostrarTodas[cat.id] ? itens.length : 3
          const itensVisiveis = itens.slice(0, limiteItens)
          const percentual = totalItens ? `${(itens.length / totalItens) * 100}%` : '0%'
          return (
            <View style={styles.col} key={cat.id}>
              <TouchableOpacity
                style={styles.colHeader}
                onPress={() => setAberta((estado) => ({ ...estado, [cat.id]: !estado[cat.id] }))}
                accessibilityRole="button"
                accessibilityState={{ expanded: expandida }}
              >
                <View style={[styles.categoryIcon, { backgroundColor: `${corCategoria}25` }]}>
                  <Ionicons name={iconeDaCategoria(cat.nome)} size={16} color={corCategoria} />
                </View>
                <View style={styles.colHeaderCopy}>
                  <Text style={styles.colHeaderText}>{cat.nome}</Text>
                  <Text style={styles.colHeaderSub}>{itens.length} {itens.length === 1 ? 'item' : 'itens'}</Text>
                </View>
                <View style={styles.expandButton}>
                  <Ionicons name={expandida ? 'chevron-up' : 'chevron-down'} size={15} color={expandida ? colors.white : colors.dark} />
                </View>
              </TouchableOpacity>
              <View style={styles.categoryProgress}>
                <View style={[styles.categoryProgressFill, { width: percentual, backgroundColor: corCategoria }]} />
              </View>
              {expandida && (
                <View style={styles.colBody}>
                  {itens.length === 0 && (
                    <Text style={styles.emptyColumn}>Nenhuma tarefa nesta etapa.</Text>
                  )}
                  {itensVisiveis.map((item, indice) => {
                  const titulo = typeof item === 'string' ? item : item.titulo ?? item.texto
                  const itemAtual = typeof item === 'string' ? { titulo } : item
                  const meta = [
                    itemAtual.tipo,
                    itemAtual.materiaId && materias.find((materia) => String(materia.id ?? materia.materiaId) === String(itemAtual.materiaId))?.nome,
                    itemAtual.data && formatarData(itemAtual.data),
                    itemAtual.duracaoMinutos ? `${itemAtual.duracaoMinutos} min` : null,
                  ].filter(Boolean).join(' · ')
                  const concluido = /conclu|done|feita/i.test(cat.nome)
                  const identificador = item.id ?? `${cat.id}-${indice}`
                  return (
                    <View key={identificador} style={styles.itemRow}>
                      <TouchableOpacity
                        style={[styles.taskCheck, concluido && { borderColor: corCategoria, backgroundColor: corCategoria }]}
                        onPress={() => alternarConclusao(itemAtual, cat)}
                        disabled={itemAtual.origem === 'cronograma'}
                        accessibilityRole="checkbox"
                        accessibilityState={{ checked: concluido, disabled: itemAtual.origem === 'cronograma' }}
                        accessibilityLabel={itemAtual.origem === 'cronograma' ? 'Evento do Cronograma' : `Concluir ${titulo}`}
                      >
                        {concluido && <Ionicons name="checkmark" size={12} color={colors.white} />}
                      </TouchableOpacity>
                      <View style={styles.itemContent}>
                        <Text style={styles.item}>{titulo}</Text>
                        {!!meta && <Text style={styles.itemMeta}>{meta}</Text>}
                      </View>
                      {itemAtual.origem !== 'cronograma' && (
                        <TouchableOpacity
                          style={styles.deleteButton}
                          onPress={() => abrirAcoes(itemAtual, cat)}
                          accessibilityRole="button"
                          accessibilityLabel="Mover tarefa"
                        >
                          <Ionicons name="ellipsis-vertical" size={14} color={colors.muted} />
                        </TouchableOpacity>
                      )}
                      <TouchableOpacity
                        style={styles.deleteButton}
                        onPress={() => handleRemover(itemAtual)}
                        accessibilityRole="button"
                        accessibilityLabel="Excluir evento"
                      >
                        <Ionicons name="trash-outline" size={14} color="#8B3030" />
                      </TouchableOpacity>
                    </View>
                  )
                  })}
                  {itens.length > 3 && (
                    <TouchableOpacity
                      style={styles.showAllButton}
                      onPress={() => setMostrarTodas((estado) => ({ ...estado, [cat.id]: !estado[cat.id] }))}
                      accessibilityRole="button"
                    >
                      <Text style={styles.showAllText}>{mostrarTodas[cat.id] ? 'Ver menos' : `Ver todas as ${itens.length} tarefas`}</Text>
                    </TouchableOpacity>
                  )}
                </View>
              )}
            </View>
          )
        })}
      </ScrollView>
      <Modal visible={modalVisivel} transparent animationType="fade" onRequestClose={() => setModalVisivel(false)}>
        <View style={styles.modalBackdrop}>
          <View style={styles.modalCard}>
            <Text style={styles.modalTitle}>Adicionar tarefa</Text>
            <TextInput style={styles.input} placeholder="Nome do evento" value={nome} onChangeText={setNome} />
            <Text style={styles.fieldLabel}>Tipo</Text>
            <View style={styles.typeRow}>
              {['Atividade', 'Prova', 'Trabalho'].map((opcao) => (
                <TouchableOpacity key={opcao} style={[styles.typeOption, tipo === opcao && styles.typeOptionActive]} onPress={() => setTipo(opcao)}>
                  <Text style={[styles.typeText, tipo === opcao && styles.typeTextActive]}>{opcao}</Text>
                </TouchableOpacity>
              ))}
            </View>
            <DatePickerField value={data} onChange={setData} />
            <MateriaPicker materias={materias} onMateriasChange={setMaterias} selectedId={materiaId} onSelect={setMateriaId} />
            <TextInput
              style={styles.input}
              placeholder="Tempo estimado (minutos, opcional)"
              value={duracaoMinutos}
              onChangeText={setDuracaoMinutos}
              keyboardType="number-pad"
            />
            <Text style={styles.modalHint}>A tarefa será criada em “A Fazer”.</Text>
            <View style={styles.modalActions}>
              <TouchableOpacity style={styles.cancelButton} onPress={() => setModalVisivel(false)}><Text style={styles.cancelText}>Cancelar</Text></TouchableOpacity>
              <TouchableOpacity style={styles.saveButton} onPress={handleAdicionar}><Text style={styles.saveText}>Criar evento</Text></TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </View>
  )
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: 16, paddingTop: 3, paddingBottom: 128 },
  eyebrow: { fontSize: 9, fontWeight: '700', letterSpacing: 0.8, color: '#596653' },
  titleRow: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8, marginTop: 2, marginBottom: 8 },
  title: { fontSize: 17, fontWeight: '800', color: colors.text },
  addTaskIcon: { width: 34, height: 34, alignItems: 'center', justifyContent: 'center', borderRadius: 17, backgroundColor: '#E4EED9' },
  summaryCard: { padding: 10, marginBottom: 8, borderRadius: 16, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  summaryHeading: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  summaryTitle: { color: colors.text, fontSize: 11, fontWeight: '700' },
  summarySubtitle: { color: colors.muted, fontSize: 8, marginTop: 2 },
  totalPill: { paddingHorizontal: 8, paddingVertical: 4, borderRadius: 10, backgroundColor: '#E4EED9' },
  totalText: { color: colors.dark, fontSize: 8, fontWeight: '700' },
  distributionBar: { height: 6, flexDirection: 'row', gap: 3, overflow: 'hidden', marginTop: 8, marginBottom: 6, borderRadius: 4, backgroundColor: '#E7EDE1' },
  summaryLegend: { flexDirection: 'row', justifyContent: 'space-between', gap: 4 },
  legendItem: { flexDirection: 'row', alignItems: 'center', gap: 3 },
  legendDot: { width: 6, height: 6, borderRadius: 3 },
  legendText: { color: '#4E5949', fontSize: 7 },
  legendCount: { color: colors.dark, fontSize: 7, fontWeight: '700' },
  col: { marginBottom: 8, padding: 8, borderRadius: 15, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  colHeader: { minHeight: 34, flexDirection: 'row', alignItems: 'center', gap: 8 },
  categoryIcon: { width: 27, height: 27, alignItems: 'center', justifyContent: 'center', borderRadius: 8 },
  colHeaderCopy: { flex: 1, gap: 1 },
  colHeaderText: { color: colors.text, fontSize: 10, fontWeight: '700' },
  colHeaderSub: { color: colors.muted, fontSize: 7 },
  expandButton: { width: 22, height: 22, alignItems: 'center', justifyContent: 'center', borderRadius: 11, backgroundColor: '#E4EED9' },
  categoryProgress: { height: 4, overflow: 'hidden', marginTop: 5, borderRadius: 3, backgroundColor: '#E4EED9' },
  categoryProgressFill: { height: '100%', borderRadius: 3 },
  colBody: { paddingTop: 7, gap: 5 },
  emptyColumn: { paddingVertical: 12, color: colors.muted, fontSize: 9, textAlign: 'center' },
  itemRow: { minHeight: 42, flexDirection: 'row', alignItems: 'center', gap: 7, paddingVertical: 5, paddingHorizontal: 7, borderRadius: 10, backgroundColor: '#F3F7EB' },
  taskCheck: { width: 16, height: 16, alignItems: 'center', justifyContent: 'center', borderWidth: 1.5, borderColor: '#95A58D', borderRadius: 8, backgroundColor: colors.bg },
  itemContent: { flex: 1 },
  item: { color: colors.text, fontSize: 9, fontWeight: '600' },
  itemMeta: { color: colors.muted, fontSize: 7, marginTop: 2 },
  deleteButton: { width: 22, height: 24, alignItems: 'center', justifyContent: 'center' },
  showAllButton: { alignSelf: 'center', paddingHorizontal: 10, paddingVertical: 3 },
  showAllText: { color: colors.dark, fontSize: 8, fontWeight: '700' },
  modalBackdrop: { flex: 1, backgroundColor: 'rgba(0,0,0,0.4)', justifyContent: 'center', padding: 22 },
  modalCard: { backgroundColor: colors.bg, borderRadius: 12, padding: 20 },
  modalTitle: { color: colors.text, fontSize: 18, fontWeight: '700', marginBottom: 14 },
  input: { backgroundColor: '#fff', borderWidth: 1, borderColor: '#d4ddcc', borderRadius: 7, paddingHorizontal: 12, paddingVertical: 10, marginBottom: 12, color: colors.text },
  fieldLabel: { color: colors.text, fontWeight: '600', marginBottom: 8 },
  typeRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 8, marginBottom: 14 },
  typeOption: { borderWidth: 1, borderColor: colors.dark2, borderRadius: 6, paddingHorizontal: 12, paddingVertical: 7 },
  typeOptionActive: { backgroundColor: colors.dark2 },
  typeText: { color: colors.dark2, fontSize: 12 },
  typeTextActive: { color: '#fff' },
  modalHint: { color: colors.muted, fontSize: 12, marginBottom: 16 },
  modalActions: { flexDirection: 'row', justifyContent: 'flex-end', alignItems: 'center', gap: 12 },
  cancelButton: { padding: 10 },
  cancelText: { color: colors.muted, fontWeight: '600' },
  saveButton: { backgroundColor: colors.dark2, borderRadius: 7, paddingHorizontal: 14, paddingVertical: 10 },
  saveText: { color: '#fff', fontWeight: '700' },
})
