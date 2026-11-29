import { useCallback, useState } from 'react'
import { useFocusEffect } from '@react-navigation/native'
import { Alert, ScrollView, StyleSheet, Switch, Text, View } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import { buscarPreferencias, salvarPreferencias } from '../api/notificationsApi'
import Header from '../components/Header'
import { colors } from '../theme/colors'

const OPCOES = [
  {
    chave: 'receberNotificacoes',
    legado: 'Receber notificações',
    titulo: 'Receber notificações',
    descricao: 'Ativa ou desativa todas as notificações',
    icone: 'notifications-outline',
    grupo: 'GERAL',
  },
  {
    chave: 'notificacoesPush',
    legado: 'Notificações push',
    titulo: 'Notificações push',
    icone: 'phone-portrait-outline',
    grupo: 'CANAIS',
  },
  {
    chave: 'notificacoesEmail',
    legado: 'Notificações por email',
    titulo: 'Notificações por e-mail',
    icone: 'mail-outline',
    grupo: 'CANAIS',
  },
  {
    chave: 'lembretes',
    legado: 'Lembretes',
    titulo: 'Lembretes',
    icone: 'time-outline',
    grupo: 'TIPOS',
  },
  {
    chave: 'somNotificacao',
    legado: 'Som de notificação',
    titulo: 'Som de notificação',
    icone: 'volume-medium-outline',
    grupo: 'PREFERÊNCIAS',
  },
]

const PADRAO = {
  naoPerturbe: true,
  receberNotificacoes: true,
  notificacoesPush: true,
  notificacoesEmail: true,
  lembretes: true,
  somNotificacao: true,
}

function normalizarPreferencias(salvas = {}) {
  const preferencias = salvas && typeof salvas === 'object' ? salvas : {}
  return OPCOES.reduce((resultado, opcao) => {
    resultado[opcao.chave] = preferencias[opcao.chave] ?? preferencias[opcao.legado] ?? PADRAO[opcao.chave]
    return resultado
  }, { ...PADRAO, ...preferencias })
}

export default function ConfigNotificacoesScreen({ navigation }) {
  const [prefs, setPrefs] = useState(PADRAO)
  const [carregando, setCarregando] = useState(true)

  useFocusEffect(useCallback(() => {
    let ativo = true
    setCarregando(true)
    buscarPreferencias()
      .then((salvas) => { if (ativo) setPrefs(normalizarPreferencias(salvas)) })
      .catch(() => {
        if (ativo) Alert.alert('Erro', 'Não foi possível carregar as preferências de notificações.')
      })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, []))

  async function alternar(chave, valor) {
    const anteriores = prefs
    const atualizadas = { ...prefs, [chave]: valor }
    setPrefs(atualizadas)
    try {
      await salvarPreferencias(atualizadas)
    } catch {
      setPrefs(anteriores)
      Alert.alert('Erro', 'Não foi possível salvar esta preferência.')
    }
  }

  const grupos = ['GERAL', 'CANAIS', 'TIPOS', 'PREFERÊNCIAS']

  return (
    <View style={styles.container}>
      <Header navigation={navigation} showBack compact title="Configurações" showRightAction={false} />
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        {grupos.map((grupo) => {
          const opcoes = OPCOES.filter((opcao) => opcao.grupo === grupo)
          return (
            <View key={grupo} style={styles.group}>
              <Text style={styles.groupTitle}>{grupo}</Text>
              <View style={styles.groupCard}>
                {opcoes.map((opcao, indice) => (
                  <View key={opcao.chave} style={[styles.optionRow, indice > 0 && styles.rowDivider]}>
                    <View style={styles.optionIcon}>
                      <Ionicons name={opcao.icone} size={16} color={colors.dark} />
                    </View>
                    <View style={styles.optionCopy}>
                      <Text style={styles.optionTitle}>{opcao.titulo}</Text>
                      {!!opcao.descricao && <Text style={styles.optionDescription}>{opcao.descricao}</Text>}
                    </View>
                    <Switch
                      value={Boolean(prefs[opcao.chave])}
                      onValueChange={(valor) => alternar(opcao.chave, valor)}
                      disabled={carregando}
                      trackColor={{ false: '#D9E5D1', true: '#ACD095' }}
                      thumbColor={prefs[opcao.chave] ? colors.dark : '#FFFFFF'}
                      accessibilityLabel={opcao.titulo}
                    />
                  </View>
                ))}
              </View>
            </View>
          )
        })}
        {prefs.localOnly && (
          <Text style={styles.localNotice}>Preferências salvas somente neste dispositivo durante o desenvolvimento.</Text>
        )}
      </ScrollView>
    </View>
  )
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: 16, paddingTop: 1, paddingBottom: 24 },
  group: { marginBottom: 12 },
  groupTitle: { color: '#66715F', fontSize: 8, fontWeight: '700', letterSpacing: 0.6, marginBottom: 6, marginLeft: 2 },
  groupCard: { overflow: 'hidden', borderRadius: 16, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  optionRow: { minHeight: 55, flexDirection: 'row', alignItems: 'center', gap: 8, paddingHorizontal: 10, paddingVertical: 8 },
  rowDivider: { borderTopWidth: 1, borderTopColor: '#E9EFE4' },
  optionIcon: { width: 30, height: 30, alignItems: 'center', justifyContent: 'center', borderRadius: 9, backgroundColor: '#E4EED9' },
  optionCopy: { flex: 1 },
  optionTitle: { color: colors.text, fontSize: 9, fontWeight: '600' },
  optionDescription: { color: colors.muted, fontSize: 8, marginTop: 2 },
  localNotice: { color: colors.muted, fontSize: 8, lineHeight: 13, textAlign: 'center', marginTop: 1 },
})
