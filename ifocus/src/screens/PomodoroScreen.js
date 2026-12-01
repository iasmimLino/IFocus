import { useEffect, useRef, useState } from 'react'
import { View, Text, Image, TouchableOpacity, StyleSheet, ScrollView, useWindowDimensions } from 'react-native'
import Svg, { Circle } from 'react-native-svg'
import { Ionicons } from '@expo/vector-icons'
import { buscarConfig, salvarConfig, iniciarNovaSessao, registrarEstudo } from '../api/pomodoroApi'
import Header from '../components/Header'
import PomodoroConfigModal from '../components/PomodoroConfigModal'
import { colors } from '../theme/colors'

const mascotePulandoFeliz = require('../../assets/Mascote pulando feliz.png')

function formatar(segundos) {
  const s = Math.max(0, segundos)
  const m = String(Math.floor(s / 60)).padStart(2, '0')
  const ss = String(s % 60).padStart(2, '0')
  return `${m} : ${ss}`
}

const RAIO = 88
const CIRCUNFERENCIA = 2 * Math.PI * RAIO

// A associação do Pomodoro a matérias está pausada; registrarEstudo permanece disponível para uma integração futura.

/**
 * Fluxo de uma sessão de estudo (Pomodoro):
 *   etapa 1: foco -> etapa 2: relaxamento -> etapa 3: foco -> ...
 *   até `etapas` no total.
 * Ao terminar a última etapa de uma sessão, a PRÓXIMA sessão começa
 * automaticamente (sessões "encadeadas"), sem precisar apertar Iniciar
 * de novo. O botão "Encerrar" continua disponível pra parar tudo na
 * hora, manualmente.
 */
export default function PomodoroScreen({ navigation }) {
  const { width: screenWidth } = useWindowDimensions()
  const [config, setConfig] = useState(null)
  const [erroConfig, setErroConfig] = useState('')
  const [erroSalvarConfig, setErroSalvarConfig] = useState('')
  const [erroSessao, setErroSessao] = useState('')
  const [tentativaConfig, setTentativaConfig] = useState(0)
  const [status, setStatus] = useState('parado') // parado | rodando | pausado | encerrada
  const [etapaAtual, setEtapaAtual] = useState(1) // 1-indexed
  const [restante, setRestante] = useState(0)
  const [configAberta, setConfigAberta] = useState(false)
  const intervalRef = useRef(null)
  const avancandoEtapaRef = useRef(false)
  const etapaFocoRegistradaRef = useRef(false)
  const clientKeyRef = useRef(null)
  const ringSize = Math.min(258, Math.max(1, screenWidth - 40))
  const ringCenterSize = ringSize * (220 / 258)
  const mascotWidth = ringSize * (102 / 258)
  const mascotHeight = mascotWidth * (213 / 158)

  useEffect(() => {
    let ativo = true
    buscarConfig().then((c) => {
      if (!ativo) return
      setConfig(c)
      setRestante(c.tempoFoco)
      setErroConfig('')
    }).catch(() => {
      if (ativo) setErroConfig('Não foi possível carregar a configuração do Pomodoro. Verifique a conexão e tente novamente.')
    })
    return () => { ativo = false }
  }, [tentativaConfig])

  useEffect(() => () => clearInterval(intervalRef.current), [])

  useEffect(() => {
    if (status !== 'rodando') return
    intervalRef.current = setInterval(() => {
      setRestante((r) => {
        if (r > 1) return r - 1
        if (!avancandoEtapaRef.current) {
          avancandoEtapaRef.current = true
          avancarEtapa()
            .catch(() => {
              setErroSessao('Não foi possível registrar o progresso. Verifique a conexão e tente novamente.')
              setStatus('pausado')
            })
            .finally(() => { avancandoEtapaRef.current = false })
        }
        return 0
      })
    }, 1000)
    return () => clearInterval(intervalRef.current)
  }, [status, etapaAtual, config])

  async function avancarEtapa() {
    clearInterval(intervalRef.current)
    if (etapaAtual % 2 === 1 && !etapaFocoRegistradaRef.current) {
      clientKeyRef.current = clientKeyRef.current
        || `${config.sessaoAtual}-${etapaAtual}-${Date.now()}`
      await registrarEstudo({
        tipo: 'FOCO',
        duracaoPlanejadaSegundos: config.tempoFoco,
        duracaoConcluidaSegundos: config.tempoFoco,
        clientKey: clientKeyRef.current,
      })
      etapaFocoRegistradaRef.current = true
    }
    setErroSessao('')
    const proxima = etapaAtual + 1

    if (config.etapas && proxima > config.etapas) {
      // sessão atual terminou -> encadeia direto na próxima sessão
      const novoConfig = await iniciarNovaSessao()
      setConfig(novoConfig)
      setEtapaAtual(1)
      setRestante(novoConfig.tempoFoco)
      etapaFocoRegistradaRef.current = false
      clientKeyRef.current = null
      return
    }

    const emFoco = proxima % 2 === 1
    setEtapaAtual(proxima)
    setRestante(emFoco ? config.tempoFoco : config.tempoRelaxamento)
    etapaFocoRegistradaRef.current = false
    clientKeyRef.current = null
  }

  async function handleEncerrar() {
    clearInterval(intervalRef.current)
    setStatus('encerrada')
  }

  function handlePausar() {
    clearInterval(intervalRef.current)
    setStatus('pausado')
  }

  function handleIniciar() {
    if (status !== 'pausado') {
      setEtapaAtual(1)
      setRestante(config.tempoFoco)
    }
    setStatus('rodando')
  }

  function handleRedefinir() {
    clearInterval(intervalRef.current)
    setStatus('parado')
    setEtapaAtual(1)
    setRestante(config.tempoFoco)
  }

  async function handleNovaSessaoManual() {
    try {
      const novoConfig = await iniciarNovaSessao()
      setConfig(novoConfig)
      setEtapaAtual(1)
      setRestante(novoConfig.tempoFoco)
      setStatus('rodando')
      etapaFocoRegistradaRef.current = false
      clientKeyRef.current = null
      setErroSessao('')
    } catch {
      setErroSessao('Não foi possível iniciar uma nova sessão. Verifique a conexão e tente novamente.')
    }
  }

  async function handleSalvarConfig(novosValores) {
    setErroSalvarConfig('')
    try {
      const atualizado = await salvarConfig(novosValores)
      const duracaoAnterior = etapaAtual % 2 === 1 ? config.tempoFoco : config.tempoRelaxamento
      const duracaoNova = etapaAtual % 2 === 1 ? atualizado.tempoFoco : atualizado.tempoRelaxamento
      setConfig(atualizado)
      setRestante((valor) => status === 'rodando'
        ? Math.max(1, valor + duracaoNova - duracaoAnterior)
        : atualizado.tempoFoco)
      setConfigAberta(false)
    } catch {
      setErroSalvarConfig('Não foi possível salvar as configurações do Pomodoro. Verifique a conexão.')
    }
  }

  if (!config) {
    return (
      <View style={styles.container}>
        <Header navigation={navigation} />
        <View style={styles.loadState}>
          {erroConfig ? (
            <>
              <Text style={styles.loadError}>{erroConfig}</Text>
              <TouchableOpacity onPress={() => setTentativaConfig((tentativa) => tentativa + 1)}>
                <Text style={styles.retryText}>Tentar novamente</Text>
              </TouchableOpacity>
            </>
          ) : <Text>Carregando...</Text>}
        </View>
      </View>
    )
  }

  const emFoco = etapaAtual % 2 === 1
  const duracaoEtapa = emFoco ? config.tempoFoco : config.tempoRelaxamento
  const progresso = duracaoEtapa ? restante / duracaoEtapa : 0
  const offset = CIRCUNFERENCIA * (1 - progresso)
  const tempoTotal = config.etapas
    ? Math.ceil(config.etapas / 2) * config.tempoFoco + Math.floor(config.etapas / 2) * config.tempoRelaxamento
    : null
  const estadoSessao = status === 'rodando'
    ? `Em andamento · ${formatar(restante)} restantes`
    : status === 'pausado'
      ? 'Pausada'
      : status === 'encerrada'
        ? 'Interrompida'
        : 'Pronta para começar'

  return (
    <View style={styles.container}>
      <Header navigation={navigation} title="Pomodoro" compact />
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        {!!erroSessao && <Text style={styles.operationError}>{erroSessao}</Text>}
        <View style={styles.sessionCard}>
          <View style={styles.sessionIcon}>
            <Ionicons name="timer-outline" size={18} color={colors.dark} />
          </View>
          <View style={styles.sessionCopy}>
            <Text style={styles.sessionTitle}>Sessão de Estudos #{config.sessaoAtual}</Text>
            <Text style={styles.sessionStatus}>{estadoSessao}</Text>
          </View>
          <TouchableOpacity
            style={styles.editButton}
            onPress={() => setConfigAberta(true)}
            hitSlop={8}
            accessibilityRole="button"
            accessibilityLabel="Editar duração da sessão"
          >
            <Ionicons name="create-outline" size={17} color={colors.white} />
          </TouchableOpacity>
        </View>

        <View style={[styles.ringWrap, { width: ringSize, height: ringSize }]}>
          <Svg width={ringSize} height={ringSize} viewBox="0 0 258 258" style={StyleSheet.absoluteFill}>
            <Circle cx="129" cy="129" r="119" stroke={status === 'encerrada' ? colors.dark : '#C9E0B8'} strokeWidth="4" strokeDasharray="1 9" strokeLinecap="round" fill="none" />
            {(status === 'rodando' || status === 'pausado') && (
              <Circle
                cx="129"
                cy="129"
                r="119"
                stroke={colors.dark}
                strokeWidth="4"
                strokeDasharray={`${Math.max(1, CIRCUNFERENCIA * (1 - progresso) * (119 / RAIO))} 1000`}
                strokeLinecap="round"
                fill="none"
                rotation="-90"
                origin="129, 129"
              />
            )}
          </Svg>
          <Svg width={ringCenterSize} height={ringCenterSize} viewBox="0 0 200 200">
            <Circle
              cx="100"
              cy="100"
              r={RAIO}
              stroke={status === 'encerrada' ? colors.dark : '#E4EED9'}
              strokeWidth={14}
              fill="none"
            />
            <Circle
              cx="100"
              cy="100"
              r={RAIO}
              stroke={status === 'encerrada' ? colors.dark : emFoco ? colors.dark2 : colors.mid}
              strokeWidth={14}
              fill="none"
              strokeLinecap="round"
              strokeDasharray={`${CIRCUNFERENCIA} ${CIRCUNFERENCIA}`}
              strokeDashoffset={offset}
              rotation="-90"
              origin="100, 100"
            />
          </Svg>
          <View style={[styles.ringCenter, { width: ringCenterSize, height: ringCenterSize }]}>
            {status === 'encerrada' ? (
              <Image
                source={mascotePulandoFeliz}
                style={[styles.completedMascot, { width: mascotWidth, height: mascotHeight }]}
                resizeMode="contain"
              />
            ) : (
              <Text style={styles.clockText}>
                {formatar(restante || (status === 'parado' ? config.tempoFoco : 0))}
                {'\n'}
                <Text style={styles.clockSub}>
                  {status === 'parado' ? 'pronta para começar' : status === 'pausado' ? 'pausada' : emFoco ? 'estude' : 'relaxe'}
                </Text>
              </Text>
            )}
          </View>
        </View>

        {status === 'encerrada' && (
          <View style={styles.completedCopy}>
            <Text style={styles.completedTitle}>Sessão interrompida</Text>
            <Text style={styles.completedSubtitle}>Somente etapas concluídas são registradas</Text>
          </View>
        )}

        <View style={styles.controls}>
          {status === 'encerrada' ? (
            <TouchableOpacity style={styles.controlItem} onPress={() => navigation.navigate('Análises')} accessibilityRole="button">
              <View style={styles.controlIcon}><Ionicons name="time-outline" size={18} color={colors.dark} /></View>
              <Text style={styles.controlLabel}>Histórico</Text>
            </TouchableOpacity>
          ) : (
            <TouchableOpacity style={styles.controlItem} onPress={() => setConfigAberta(true)} accessibilityRole="button">
              <View style={styles.controlIcon}><Ionicons name="options-outline" size={18} color={colors.dark} /></View>
              <Text style={styles.controlLabel}>Ajustes</Text>
            </TouchableOpacity>
          )}
          {status === 'rodando' ? (
            <TouchableOpacity style={styles.controlItem} onPress={handlePausar} accessibilityRole="button">
              <View style={[styles.mainControlIcon, styles.pauseIcon]}><Ionicons name="pause" size={20} color={colors.white} /></View>
              <Text style={styles.controlLabel}>Pausar</Text>
            </TouchableOpacity>
          ) : status === 'encerrada' ? (
            <TouchableOpacity style={styles.controlItem} onPress={handleNovaSessaoManual} accessibilityRole="button">
              <View style={styles.mainControlIcon}><Ionicons name="refresh" size={20} color={colors.white} /></View>
              <Text style={styles.controlLabel}>Nova sessão</Text>
            </TouchableOpacity>
          ) : (
            <TouchableOpacity style={styles.controlItem} onPress={handleIniciar} accessibilityRole="button">
              <View style={styles.mainControlIcon}><Ionicons name="play" size={20} color={colors.white} /></View>
              <Text style={styles.controlLabel}>{status === 'pausado' ? 'Retomar' : 'Iniciar'}</Text>
            </TouchableOpacity>
          )}
          {status === 'encerrada' ? (
            <TouchableOpacity style={styles.controlItem} onPress={() => setConfigAberta(true)} accessibilityRole="button">
              <View style={styles.controlIcon}><Ionicons name="options-outline" size={18} color={colors.dark} /></View>
              <Text style={styles.controlLabel}>Ajustes</Text>
            </TouchableOpacity>
          ) : status === 'parado' ? (
            <TouchableOpacity style={styles.controlItem} onPress={handleRedefinir} accessibilityRole="button">
              <View style={styles.controlIcon}><Ionicons name="refresh" size={18} color={colors.dark} /></View>
              <Text style={styles.controlLabel}>Redefinir</Text>
            </TouchableOpacity>
          ) : (
            <TouchableOpacity style={styles.controlItem} onPress={handleEncerrar} accessibilityRole="button">
              <View style={[styles.controlIcon, styles.stopIcon]}><Ionicons name="stop" size={17} color="#A33B35" /></View>
              <Text style={styles.controlLabel}>Encerrar</Text>
            </TouchableOpacity>
          )}
        </View>

        <View style={styles.metrics}>
          <View style={styles.metricCard}>
            <View style={styles.metricIcon}><Ionicons name="radio-button-on-outline" size={15} color={colors.dark} /></View>
            <View><Text style={styles.metricLabel}>Foco</Text><Text style={styles.metricValue}>{formatar(config.tempoFoco)}</Text></View>
          </View>
          <View style={styles.metricCard}>
            <View style={styles.metricIcon}><Ionicons name="cafe-outline" size={15} color={colors.dark} /></View>
            <View><Text style={styles.metricLabel}>Pausa</Text><Text style={styles.metricValue}>{formatar(config.tempoRelaxamento)}</Text></View>
          </View>
          <View style={styles.metricCard}>
            <View style={styles.metricIcon}><Ionicons name="time-outline" size={15} color={colors.dark} /></View>
            <View><Text style={styles.metricLabel}>Tempo total</Text><Text style={styles.metricValue}>{tempoTotal ? formatar(tempoTotal) : 'Livre'}</Text></View>
          </View>
          <View style={styles.metricCard}>
            <View style={styles.metricIcon}><Ionicons name="layers-outline" size={15} color={colors.dark} /></View>
            <View><Text style={styles.metricLabel}>Etapas</Text><Text style={styles.metricValue}>{config.etapas ? `${config.etapas} etapas` : 'Sem limite'}</Text></View>
          </View>
        </View>
      </ScrollView>
      <PomodoroConfigModal
        visible={configAberta}
        config={config}
        erroSalvar={erroSalvarConfig}
        onCancel={() => setConfigAberta(false)}
        onSalvar={handleSalvarConfig}
      />
    </View>
  )
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.bg },
  loadState: { flex: 1, alignItems: 'center', justifyContent: 'center', padding: 20, gap: 12 },
  loadError: { color: colors.text, textAlign: 'center' },
  retryText: { color: colors.dark, fontWeight: '700' },
  content: { alignItems: 'center', paddingHorizontal: 20, paddingTop: 8, paddingBottom: 24 },
  operationError: { width: '100%', padding: 8, borderRadius: 10, marginBottom: 8, backgroundColor: '#FCE8E8', color: '#8C302B', fontSize: 10, textAlign: 'center' },
  sessionCard: { width: '100%', minHeight: 54, flexDirection: 'row', alignItems: 'center', gap: 9, paddingHorizontal: 10, borderRadius: 18, backgroundColor: colors.dark, elevation: 3 },
  sessionIcon: { width: 30, height: 30, alignItems: 'center', justifyContent: 'center', borderRadius: 15, backgroundColor: '#ACD095' },
  sessionCopy: { flex: 1 },
  sessionTitle: { color: colors.white, fontSize: 11, fontWeight: '700' },
  sessionStatus: { color: '#D5E4C8', fontSize: 8, marginTop: 2 },
  editButton: { width: 28, height: 28, alignItems: 'center', justifyContent: 'center', borderRadius: 14, backgroundColor: 'rgba(255,255,255,0.16)' },
  ringWrap: { alignItems: 'center', justifyContent: 'center', marginTop: 6, marginBottom: 4 },
  ringCenter: { position: 'absolute', alignItems: 'center', justifyContent: 'center', overflow: 'visible' },
  completedMascot: { transform: [{ scale: 0.96 }] },
  clockText: { fontSize: 28, lineHeight: 34, fontWeight: '800', textAlign: 'center', color: colors.dark },
  clockSub: { fontSize: 9, lineHeight: 14, fontWeight: '500', color: colors.muted },
  completedCopy: { alignItems: 'center', marginTop: -4, marginBottom: 11 },
  completedTitle: { color: colors.dark, fontSize: 12, fontWeight: '800' },
  completedSubtitle: { color: colors.muted, fontSize: 8, marginTop: 2 },
  controls: { width: '100%', minHeight: 68, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-around', paddingHorizontal: 8, marginTop: 3, marginBottom: 9, borderRadius: 17, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8', elevation: 1 },
  controlItem: { flex: 1, alignItems: 'center', justifyContent: 'center', gap: 3 },
  controlIcon: { width: 30, height: 30, alignItems: 'center', justifyContent: 'center', borderRadius: 15, backgroundColor: '#E4EED9' },
  mainControlIcon: { width: 38, height: 38, alignItems: 'center', justifyContent: 'center', borderRadius: 19, backgroundColor: colors.dark, elevation: 2 },
  pauseIcon: { backgroundColor: colors.dark },
  stopIcon: { backgroundColor: '#FCE8E8' },
  controlLabel: { color: '#52624E', fontSize: 8 },
  metrics: { width: '100%', flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'space-between', gap: 7 },
  metricCard: { width: '48.5%', minHeight: 42, flexDirection: 'row', alignItems: 'center', gap: 7, paddingHorizontal: 8, borderRadius: 12, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  metricIcon: { width: 22, height: 22, alignItems: 'center', justifyContent: 'center', borderRadius: 7, backgroundColor: '#E4EED9' },
  metricLabel: { color: '#727A70', fontSize: 7 },
  metricValue: { color: colors.dark, fontSize: 9, fontWeight: '700', marginTop: 1 },
})
