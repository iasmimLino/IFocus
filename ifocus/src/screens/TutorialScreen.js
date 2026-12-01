import { useCallback, useState } from 'react'
import { useFocusEffect } from '@react-navigation/native'
import AsyncStorage from '@react-native-async-storage/async-storage'
import { Image, ScrollView, StyleSheet, Text, TouchableOpacity, View, useWindowDimensions } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import Header from '../components/Header'
import { ETAPAS_TUTORIAL } from '../components/TutorialGuide'
import { colors } from '../theme/colors'

const mascoteTutorial = require('../../assets/Mascote do tutorial.png')

const STORAGE_KEY = 'ifocus:tutorial:completed'
const ICONES = ['home-outline', 'calendar-outline', 'timer-outline', 'list-outline', 'stats-chart-outline']
const DURACOES = ['1 min', '2 min', '2 min', '1 min', '1 min']
const TITULOS = ['Dashboard e indicadores', 'Cronograma e calendário', 'Sessões de Pomodoro', 'Kanban de tarefas', 'Estatísticas']
const DESCRICOES = [
  'Entenda seus números da semana.',
  'Organize provas, eventos e compromissos.',
  'Estude em blocos de foco intercalados com pausas.',
  'Mova suas tarefas entre as etapas do quadro.',
  'Acompanhe seu tempo de estudo e atividades.',
]

function lerConcluidos(dados) {
  if (!Array.isArray(dados)) return []
  return dados.filter((rota) => ETAPAS_TUTORIAL.some((etapa) => etapa.rota === rota))
}

export default function TutorialScreen({ navigation }) {
  const { width: screenWidth } = useWindowDimensions()
  const [concluidos, setConcluidos] = useState([])
  const [guiaAberto, setGuiaAberto] = useState(null)
  const [erro, setErro] = useState('')

  useFocusEffect(useCallback(() => {
    let ativo = true
    AsyncStorage.getItem(STORAGE_KEY)
      .then((salvas) => {
        if (ativo) setConcluidos(lerConcluidos(salvas ? JSON.parse(salvas) : []))
      })
      .catch(() => { if (ativo) setErro('Não foi possível carregar o progresso do tutorial.') })
    return () => { ativo = false }
  }, []))

  async function alternarConclusao(rota) {
    const anteriores = concluidos
    const atualizados = concluidos.includes(rota)
      ? concluidos.filter((item) => item !== rota)
      : [...concluidos, rota]
    setConcluidos(atualizados)
    setErro('')
    try {
      await AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(atualizados))
    } catch {
      setConcluidos(anteriores)
      setErro('Não foi possível salvar o progresso do tutorial.')
    }
  }

  function iniciarGuia(indice) {
    navigation.navigate('MainTabs', {
      screen: ETAPAS_TUTORIAL[indice].rota,
      iniciarTutorial: indice,
    })
  }

  const percentual = `${(concluidos.length / ETAPAS_TUTORIAL.length) * 100}%`
  const mascotWidth = Math.min(96, Math.max(56, (screenWidth - 32) * 0.27))
  const mascotHeight = mascotWidth * (209 / 202)

  return (
    <View style={styles.screen}>
      <Header navigation={navigation} showBack compact title="Tutorial" showRightAction={false} showRightPlaceholder={false} />
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View style={styles.hero}>
          <View style={styles.heroCopy}>
            <Text style={styles.heroTitle}>Aprenda a usar o iFocus</Text>
            <Text style={styles.heroSubtitle}>Guias rápidos para você aproveitar cada parte do app.</Text>
            <View style={styles.progressTrack}>
              <View style={[styles.progressFill, { width: percentual }]} />
            </View>
            <Text style={styles.progressText}>{concluidos.length} de {ETAPAS_TUTORIAL.length} guias concluídos</Text>
          </View>
          <Image
            source={mascoteTutorial}
            style={[styles.heroMascot, { width: mascotWidth, height: mascotHeight }]}
            resizeMode="contain"
            accessible
            accessibilityLabel="Mascote do tutorial iFocus"
          />
        </View>

        {!!erro && <Text style={styles.errorText}>{erro}</Text>}
        <Text style={styles.sectionTitle}>GUIAS</Text>
        {ETAPAS_TUTORIAL.map((etapa, indice) => {
          const concluido = concluidos.includes(etapa.rota)
          const expandido = guiaAberto === etapa.rota
          return (
            <View key={etapa.rota} style={styles.guideCard}>
              <TouchableOpacity
                style={styles.guideRow}
                onPress={() => setGuiaAberto(expandido ? null : etapa.rota)}
                accessibilityRole="button"
                accessibilityState={{ expanded: expandido }}
              >
                <View style={styles.guideIcon}>
                  <Ionicons name={ICONES[indice]} size={16} color={colors.dark} />
                </View>
                <View style={styles.guideCopy}>
                  <Text style={styles.guideTitle}>{TITULOS[indice]}</Text>
                  <Text style={styles.guideDescription}>{DESCRICOES[indice]}</Text>
                  <View style={styles.duration}>
                    <Ionicons name="time-outline" size={9} color="#7B8975" />
                    <Text style={styles.durationText}>{DURACOES[indice]}</Text>
                  </View>
                </View>
                <Ionicons
                  name={concluido ? 'checkmark-circle-outline' : 'play-circle-outline'}
                  size={19}
                  color={concluido ? colors.dark : '#5F7957'}
                />
              </TouchableOpacity>
              {expandido && (
                <View style={styles.expandedContent}>
                  <Text style={styles.expandedText}>{etapa.texto}</Text>
                  <View style={styles.expandedActions}>
                    <TouchableOpacity style={styles.startButton} onPress={() => iniciarGuia(indice)} accessibilityRole="button">
                      <Ionicons name="play" size={12} color={colors.white} />
                      <Text style={styles.startButtonText}>Iniciar guia</Text>
                    </TouchableOpacity>
                    <TouchableOpacity onPress={() => alternarConclusao(etapa.rota)} accessibilityRole="button">
                      <Text style={styles.completeButtonText}>{concluido ? 'Desmarcar' : 'Marcar concluído'}</Text>
                    </TouchableOpacity>
                  </View>
                </View>
              )}
            </View>
          )
        })}
      </ScrollView>
    </View>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: 16, paddingTop: 3, paddingBottom: 24 },
  hero: { minHeight: 116, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 7, paddingHorizontal: 11, paddingVertical: 8, marginBottom: 12, borderRadius: 16, backgroundColor: '#E4EED9' },
  heroCopy: { flex: 1 },
  heroMascot: { flexShrink: 0 },
  heroTitle: { color: colors.dark, fontSize: 14, fontWeight: '700' },
  heroSubtitle: { color: '#596653', fontSize: 9, lineHeight: 13, marginTop: 3 },
  progressTrack: { height: 4, overflow: 'hidden', marginTop: 7, borderRadius: 3, backgroundColor: colors.white },
  progressFill: { height: '100%', borderRadius: 3, backgroundColor: colors.dark },
  progressText: { color: colors.dark, fontSize: 8, fontWeight: '600', marginTop: 3 },
  sectionTitle: { color: '#66715F', fontSize: 8, fontWeight: '700', letterSpacing: 0.6, marginBottom: 5, marginLeft: 2 },
  guideCard: { overflow: 'hidden', marginBottom: 7, borderRadius: 14, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8', elevation: 1 },
  guideRow: { minHeight: 58, flexDirection: 'row', alignItems: 'center', gap: 8, paddingHorizontal: 9, paddingVertical: 7 },
  guideIcon: { width: 25, height: 25, alignItems: 'center', justifyContent: 'center', borderRadius: 8, backgroundColor: '#E4EED9' },
  guideCopy: { flex: 1 },
  guideTitle: { color: colors.text, fontSize: 9, fontWeight: '600' },
  guideDescription: { color: '#66715F', fontSize: 7, marginTop: 2 },
  duration: { flexDirection: 'row', alignItems: 'center', gap: 2, marginTop: 3 },
  durationText: { color: '#7B8975', fontSize: 7 },
  expandedContent: { paddingHorizontal: 10, paddingTop: 8, paddingBottom: 10, borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: '#E1EBD8' },
  expandedText: { color: colors.text, fontSize: 8, lineHeight: 13 },
  expandedActions: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', marginTop: 8 },
  startButton: { minHeight: 29, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 5, paddingHorizontal: 9, borderRadius: 8, backgroundColor: colors.dark },
  startButtonText: { color: colors.white, fontSize: 8, fontWeight: '700' },
  completeButtonText: { color: colors.dark, fontSize: 8, fontWeight: '700' },
  errorText: { color: '#8B3030', fontSize: 9, marginBottom: 8 },
})
