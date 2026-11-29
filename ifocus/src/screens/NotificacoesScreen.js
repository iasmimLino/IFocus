import { useCallback, useState } from 'react'
import { useFocusEffect } from '@react-navigation/native'
import { ActivityIndicator, ScrollView, StyleSheet, Switch, Text, TouchableOpacity, View } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import { buscarPreferencias, listarNotificacoes, salvarPreferencias } from '../api/notificationsApi'
import Header from '../components/Header'
import { colors } from '../theme/colors'

const PREFERENCIAS_PADRAO = {
  naoPerturbe: true,
  receberNotificacoes: true,
  notificacoesPush: true,
  notificacoesEmail: true,
  lembretes: true,
  somNotificacao: true,
}

function dataDaNotificacao(notificacao) {
  const valor = notificacao.criadoEm || notificacao.createdAt || notificacao.dataHora || notificacao.data
  if (!valor) return null
  if (/^\d{4}-\d{2}-\d{2}$/.test(valor)) {
    const [ano, mes, dia] = valor.split('-').map(Number)
    return new Date(ano, mes - 1, dia)
  }
  const data = new Date(valor)
  return Number.isNaN(data.getTime()) ? null : data
}

function grupoDaNotificacao(notificacao) {
  const relativo = `${notificacao.quando || notificacao.tempo || ''}`.toLocaleLowerCase('pt-BR')
  if (relativo.includes('ontem')) return 'ONTEM'

  const data = dataDaNotificacao(notificacao)
  if (!data) return 'HOJE'

  const hoje = new Date()
  const inicioHoje = new Date(hoje.getFullYear(), hoje.getMonth(), hoje.getDate())
  const inicioNotificacao = new Date(data.getFullYear(), data.getMonth(), data.getDate())
  const diferencaDias = Math.round((inicioHoje - inicioNotificacao) / 86400000)
  if (diferencaDias <= 0) return 'HOJE'
  if (diferencaDias === 1) return 'ONTEM'
  return 'ANTERIORES'
}

function iconeDaNotificacao(notificacao) {
  const titulo = `${notificacao.titulo || notificacao.mensagem || ''}`.toLocaleLowerCase('pt-BR')
  if (titulo.includes('atrasad')) return { nome: 'alert', cor: '#C74B43', fundo: '#FCE6E4' }
  if (titulo.includes('evento') || titulo.includes('marcad')) return { nome: 'calendar-outline', cor: colors.dark, fundo: '#E4EED9' }
  if (titulo.includes('sessão') || titulo.includes('estudo')) return { nome: 'timer-outline', cor: colors.dark, fundo: '#E4EED9' }
  if (titulo.includes('atividade') || titulo.includes('tarefa')) return { nome: 'document-text-outline', cor: colors.dark, fundo: '#E4EED9' }
  return { nome: 'notifications-outline', cor: colors.dark, fundo: '#E4EED9' }
}

function estaNaoLida(notificacao) {
  return notificacao.naoLida === true
    || notificacao.lida === false
    || notificacao.lido === false
    || notificacao.read === false
    || notificacao.unread === true
}

function textoHorario(notificacao) {
  if (notificacao.quando || notificacao.tempo) return notificacao.quando || notificacao.tempo
  const data = dataDaNotificacao(notificacao)
  return data
    ? new Intl.DateTimeFormat('pt-BR', { hour: '2-digit', minute: '2-digit' }).format(data)
    : ''
}

export default function NotificacoesScreen({ navigation }) {
  const [lista, setLista] = useState([])
  const [prefs, setPrefs] = useState(PREFERENCIAS_PADRAO)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [idsLidas, setIdsLidas] = useState([])
  const [tentativa, setTentativa] = useState(0)

  useFocusEffect(useCallback(() => {
    let ativo = true
    setCarregando(true)
    setErro('')
    Promise.all([listarNotificacoes(), buscarPreferencias()])
      .then(([notificacoes, preferencias]) => {
        if (!Array.isArray(notificacoes)) throw new Error('A resposta de notificações não é uma lista.')
        if (!ativo) return
        setLista(notificacoes)
        setPrefs({ ...PREFERENCIAS_PADRAO, ...preferencias })
        setIdsLidas([])
      })
      .catch(() => { if (ativo) setErro('Não foi possível carregar as notificações. Verifique a conexão e tente novamente.') })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, [tentativa]))

  async function alternarPreferencia(chave, valor) {
    const anteriores = prefs
    const atualizadas = { ...prefs, [chave]: valor }
    setPrefs(atualizadas)
    try {
      await salvarPreferencias(atualizadas)
    } catch {
      setPrefs(anteriores)
      setErro('Não foi possível salvar essa configuração.')
    }
  }

  const grupos = ['HOJE', 'ONTEM', 'ANTERIORES']
    .map((titulo) => ({
      titulo,
      itens: lista.filter((notificacao) => grupoDaNotificacao(notificacao) === titulo),
    }))
    .filter((grupo) => grupo.itens.length > 0)
  const naoLidas = grupos.reduce((total, grupo) => total + grupo.itens.filter((notificacao, indice) => {
    const id = String(notificacao.id ?? `${grupo.titulo}-${indice}`)
    return estaNaoLida(notificacao) && !idsLidas.includes(id)
  }).length, 0)

  return (
    <View style={styles.container}>
      <Header
        navigation={navigation}
        showBack
        compact
        title="Notificações"
        rightIcon="settings-outline"
        rightAccessibilityLabel="Configurações de notificações"
        onRightActionPress={() => navigation.navigate('ConfigNotificacoes')}
      />
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View style={styles.doNotDisturb}>
          <View style={styles.doNotDisturbIcon}>
            <Ionicons name="moon-outline" size={18} color={colors.dark} />
          </View>
          <View style={styles.doNotDisturbCopy}>
            <Text style={styles.doNotDisturbTitle}>Não perturbe</Text>
            <Text style={styles.doNotDisturbSubtitle}>Silencia alertas até você desativar</Text>
          </View>
          <Switch
            value={Boolean(prefs.naoPerturbe)}
            onValueChange={(value) => alternarPreferencia('naoPerturbe', value)}
            trackColor={{ false: '#D9E5D1', true: '#ACD095' }}
            thumbColor={prefs.naoPerturbe ? colors.dark : '#FFFFFF'}
            accessibilityLabel="Não perturbe"
          />
        </View>

        {!!erro && (
          <View style={styles.errorCard}>
            <Text style={styles.errorText}>{erro}</Text>
            <TouchableOpacity onPress={() => setTentativa((valor) => valor + 1)} accessibilityRole="button">
              <Text style={styles.retryText}>Tentar novamente</Text>
            </TouchableOpacity>
          </View>
        )}

        {carregando ? (
          <ActivityIndicator color={colors.dark} style={styles.loading} />
        ) : !prefs.receberNotificacoes ? (
          <View style={styles.emptyState}>
            <Ionicons name="notifications-off-outline" size={28} color={colors.mid} />
            <Text style={styles.emptyTitle}>Notificações desativadas</Text>
            <Text style={styles.emptySubtitle}>Ative o recebimento nas configurações para voltar a receber alertas.</Text>
          </View>
        ) : grupos.length ? (
          grupos.map((grupo) => (
            <View key={grupo.titulo} style={styles.group}>
              <View style={styles.groupHeading}>
                <Text style={styles.groupTitle}>{grupo.titulo}</Text>
                {grupo.titulo === 'HOJE' && naoLidas > 0 && (
                  <Text style={styles.unreadCount}>{naoLidas} não lidas</Text>
                )}
              </View>
              <View style={styles.notificationList}>
                {grupo.itens.map((notificacao, indice) => {
                  const id = String(notificacao.id ?? `${grupo.titulo}-${indice}`)
                  const lida = idsLidas.includes(id) || !estaNaoLida(notificacao)
                  const icone = iconeDaNotificacao(notificacao)
                  return (
                    <TouchableOpacity
                      key={id}
                      style={[styles.notificationRow, indice > 0 && styles.notificationDivider]}
                      onPress={() => setIdsLidas((anteriores) => anteriores.includes(id) ? anteriores : [...anteriores, id])}
                      accessibilityRole="button"
                      accessibilityLabel={`${notificacao.titulo || notificacao.mensagem || 'Notificação'}${lida ? '' : ', não lida'}`}
                    >
                      <View style={[styles.notificationIcon, { backgroundColor: icone.fundo }]}>
                        <Ionicons name={icone.nome} size={16} color={icone.cor} />
                      </View>
                      <View style={styles.notificationCopy}>
                        <Text style={styles.notificationTitle}>{notificacao.titulo || notificacao.mensagem || 'Notificação'}</Text>
                        {!!textoHorario(notificacao) && <Text style={styles.notificationTime}>{textoHorario(notificacao)}</Text>}
                      </View>
                      {!lida && <View style={styles.unreadDot} />}
                    </TouchableOpacity>
                  )
                })}
              </View>
            </View>
          ))
        ) : (
          <View style={styles.emptyState}>
            <Ionicons name="notifications-outline" size={28} color={colors.mid} />
            <Text style={styles.emptyTitle}>Tudo em dia</Text>
            <Text style={styles.emptySubtitle}>Suas notificações aparecerão aqui quando houver novidades.</Text>
          </View>
        )}

        {!carregando && lista.length > 0 && (
          <Text style={styles.endText}>Fim das notificações</Text>
        )}
      </ScrollView>
    </View>
  )
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: 16, paddingTop: 4, paddingBottom: 32 },
  doNotDisturb: { minHeight: 58, flexDirection: 'row', alignItems: 'center', gap: 9, paddingHorizontal: 11, paddingVertical: 8, marginBottom: 14, borderRadius: 16, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8', elevation: 1 },
  doNotDisturbIcon: { width: 30, height: 30, alignItems: 'center', justifyContent: 'center', borderRadius: 9, backgroundColor: '#E4EED9' },
  doNotDisturbCopy: { flex: 1 },
  doNotDisturbTitle: { color: colors.text, fontSize: 11, fontWeight: '700' },
  doNotDisturbSubtitle: { color: colors.muted, fontSize: 8, marginTop: 2 },
  group: { marginBottom: 13 },
  groupHeading: { minHeight: 21, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', paddingHorizontal: 2, marginBottom: 5 },
  groupTitle: { color: '#66715F', fontSize: 8, fontWeight: '700', letterSpacing: 0.6 },
  unreadCount: { color: colors.dark, backgroundColor: '#E4EED9', borderRadius: 10, paddingHorizontal: 7, paddingVertical: 3, fontSize: 8, fontWeight: '600' },
  notificationList: { overflow: 'hidden', borderRadius: 15, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  notificationRow: { minHeight: 49, flexDirection: 'row', alignItems: 'center', gap: 8, paddingHorizontal: 9, paddingVertical: 7 },
  notificationDivider: { borderTopWidth: 1, borderTopColor: '#E9EFE4' },
  notificationIcon: { width: 29, height: 29, alignItems: 'center', justifyContent: 'center', borderRadius: 8 },
  notificationCopy: { flex: 1 },
  notificationTitle: { color: colors.text, fontSize: 9, fontWeight: '600' },
  notificationTime: { color: colors.muted, fontSize: 8, marginTop: 2 },
  unreadDot: { width: 6, height: 6, borderRadius: 3, backgroundColor: '#36A84B' },
  emptyState: { alignItems: 'center', gap: 8, paddingHorizontal: 24, paddingVertical: 34, borderRadius: 16, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  emptyTitle: { color: colors.dark, fontSize: 12, fontWeight: '700' },
  emptySubtitle: { color: colors.muted, fontSize: 9, lineHeight: 14, textAlign: 'center' },
  endText: { color: '#8B9984', fontSize: 8, textAlign: 'center', marginTop: 2, marginBottom: 8 },
  loading: { marginVertical: 32 },
  errorCard: { padding: 12, marginBottom: 12, borderRadius: 12, backgroundColor: '#FCE8E8' },
  errorText: { color: '#8B3030', fontSize: 10 },
  retryText: { color: colors.dark, fontSize: 10, fontWeight: '700', marginTop: 7 },
})
