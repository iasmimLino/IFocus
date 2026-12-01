import { useCallback, useState } from 'react'
import { useFocusEffect } from '@react-navigation/native'
import AsyncStorage from '@react-native-async-storage/async-storage'
import { ActivityIndicator, Image, ScrollView, StyleSheet, Switch, Text, TouchableOpacity, View, useWindowDimensions } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import Header from '../components/Header'
import { colors } from '../theme/colors'

const mascoteAcessibilidade = require('../../assets/Mascote em cadeira de rodas.png')

const STORAGE_KEY = 'ifocus:accessibility-preferences'
const PADRAO = {
  tamanhoTexto: 'padrao',
  textoNegrito: false,
  altoContraste: false,
  modoEscuro: false,
  reduzirAnimacoes: false,
  descreverImagens: true,
}

const TAMANHOS_TEXTO = [
  { valor: 'pequeno', rotulo: 'Pequeno', escala: 0.88 },
  { valor: 'padrao', rotulo: 'Padrão', escala: 1 },
  { valor: 'grande', rotulo: 'Grande', escala: 1.12 },
  { valor: 'extra', rotulo: 'Extra', escala: 1.24 },
]

const OPCOES_VISUAIS = [
  { chave: 'textoNegrito', rotulo: 'Texto em negrito', icone: 'text' },
  { chave: 'altoContraste', rotulo: 'Alto contraste', icone: 'contrast-outline' },
  { chave: 'modoEscuro', rotulo: 'Modo escuro', icone: 'moon-outline' },
  { chave: 'reduzirAnimacoes', rotulo: 'Reduzir animações', icone: 'pulse-outline' },
]

function normalizarPreferencias(dados) {
  if (!dados || typeof dados !== 'object') return PADRAO
  const tamanhoValido = TAMANHOS_TEXTO.some((item) => item.valor === dados.tamanhoTexto)
  return {
    ...PADRAO,
    ...dados,
    tamanhoTexto: tamanhoValido ? dados.tamanhoTexto : PADRAO.tamanhoTexto,
  }
}

export default function AcessibilidadeScreen({ navigation }) {
  const { width: screenWidth } = useWindowDimensions()
  const [preferencias, setPreferencias] = useState(PADRAO)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')

  useFocusEffect(useCallback(() => {
    let ativo = true
    setCarregando(true)
    setErro('')
    AsyncStorage.getItem(STORAGE_KEY)
      .then((salvas) => {
        if (ativo) setPreferencias(normalizarPreferencias(salvas ? JSON.parse(salvas) : null))
      })
      .catch(() => {
        if (ativo) setErro('Não foi possível carregar as preferências de acessibilidade.')
      })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, []))

  async function atualizarPreferencia(chave, valor) {
    const anteriores = preferencias
    const atualizadas = { ...preferencias, [chave]: valor }
    setPreferencias(atualizadas)
    setErro('')
    try {
      await AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(atualizadas))
    } catch {
      setPreferencias(anteriores)
      setErro('Não foi possível salvar essa preferência.')
    }
  }

  const escalaTexto = TAMANHOS_TEXTO.find((item) => item.valor === preferencias.tamanhoTexto)?.escala ?? 1
  const corTextoPrevio = preferencias.altoContraste ? '#101410' : colors.text
  const fundoPrevio = preferencias.modoEscuro ? '#263124' : '#E5F0D8'
  const previewInnerWidth = Math.max(0, screenWidth - 32 - 36 - 8)
  const mascotWidth = Math.min(80, Math.max(48, previewInnerWidth * 0.28))
  const mascotHeight = mascotWidth * (214 / 168)

  return (
    <View style={styles.screen}>
      <Header navigation={navigation} showBack compact title="Acessibilidade" showRightAction={false} showRightPlaceholder={false} />
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View style={[styles.preview, { backgroundColor: fundoPrevio }]}>
          <View style={styles.previewCopy}>
            <Text style={styles.previewEyebrow}>PRÉVIA</Text>
            <Text style={[styles.previewTitle, { color: corTextoPrevio, fontSize: 20 * escalaTexto, fontWeight: preferencias.textoNegrito ? '800' : '700' }]}>
              Foco no que importa.
            </Text>
            <Text style={[styles.previewDescription, { color: corTextoPrevio, fontSize: 16 * escalaTexto, fontWeight: preferencias.textoNegrito ? '600' : '400' }]}>
              É assim que os textos vão aparecer no app com as suas preferências.
            </Text>
          </View>
          <Image
            source={mascoteAcessibilidade}
            style={[styles.previewMascot, { width: mascotWidth, height: mascotHeight }]}
            resizeMode="contain"
            accessible={preferencias.descreverImagens}
            accessibilityLabel={preferencias.descreverImagens ? 'Mascote iFocus utilizando recursos de acessibilidade' : undefined}
          />
        </View>

        {!!erro && <Text style={styles.errorText}>{erro}</Text>}
        {carregando ? (
          <ActivityIndicator color={colors.dark} style={styles.loading} />
        ) : (
          <>
            <Text style={styles.sectionTitle}>TAMANHO DO TEXTO</Text>
            <View style={styles.card}>
              <View style={styles.cardHeading}>
                <View style={styles.optionIcon}>
                  <Text style={styles.textIcon}>T</Text>
                </View>
                <Text style={styles.optionTitle}>Tamanho da fonte</Text>
              </View>
              <View style={styles.fontOptions}>
                {TAMANHOS_TEXTO.map((item) => {
                  const selecionado = preferencias.tamanhoTexto === item.valor
                  return (
                    <TouchableOpacity
                      key={item.valor}
                      style={[styles.fontOption, selecionado && styles.fontOptionSelected]}
                      onPress={() => atualizarPreferencia('tamanhoTexto', item.valor)}
                      accessibilityRole="radio"
                      accessibilityState={{ selected: selecionado }}
                      accessibilityLabel={item.rotulo}
                    >
                      <Text style={[styles.fontSample, selecionado && styles.fontSampleSelected, { fontSize: 11 * item.escala }]}>Aa</Text>
                      <Text style={[styles.fontLabel, selecionado && styles.fontSampleSelected]}>{item.rotulo}</Text>
                    </TouchableOpacity>
                  )
                })}
              </View>
            </View>

            <Text style={styles.sectionTitle}>VISUAL</Text>
            <View style={styles.card}>
              {OPCOES_VISUAIS.map((opcao, indice) => (
                <View key={opcao.chave} style={[styles.switchRow, indice > 0 && styles.rowDivider]}>
                  <View style={styles.optionIcon}>
                    <Ionicons name={opcao.icone} size={15} color={colors.dark} />
                  </View>
                  <Text style={styles.optionTitle}>{opcao.rotulo}</Text>
                  <Switch
                    value={preferencias[opcao.chave]}
                    onValueChange={(valor) => atualizarPreferencia(opcao.chave, valor)}
                    trackColor={{ false: '#D9E5D1', true: '#ACD095' }}
                    thumbColor={preferencias[opcao.chave] ? colors.dark : '#FFFFFF'}
                    accessibilityLabel={opcao.rotulo}
                  />
                </View>
              ))}
            </View>

            <Text style={styles.sectionTitle}>LEITURA</Text>
            <View style={styles.card}>
              <View style={styles.switchRow}>
                <View style={styles.optionIcon}>
                  <Ionicons name="image-outline" size={15} color={colors.dark} />
                </View>
                <View style={styles.optionCopy}>
                  <Text style={styles.optionTitle}>Descrever imagens</Text>
                  <Text style={styles.optionSubtitle}>Para leitores de tela</Text>
                </View>
                <Switch
                  value={preferencias.descreverImagens}
                  onValueChange={(valor) => atualizarPreferencia('descreverImagens', valor)}
                  trackColor={{ false: '#D9E5D1', true: '#ACD095' }}
                  thumbColor={preferencias.descreverImagens ? colors.dark : '#FFFFFF'}
                  accessibilityLabel="Descrever imagens para leitores de tela"
                />
              </View>
            </View>
          </>
        )}
      </ScrollView>
    </View>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: 16, paddingTop: 3, paddingBottom: 24 },
  preview: { minHeight: 153, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8, paddingHorizontal: 18, paddingVertical: 12, marginBottom: 12, borderRadius: 20 },
  previewCopy: { flex: 1 },
  previewMascot: { flexShrink: 0 },
  previewEyebrow: { color: '#66715F', fontSize: 11, letterSpacing: 0.5, marginBottom: 6 },
  previewTitle: { lineHeight: 26 },
  previewDescription: { lineHeight: 21, marginTop: 4 },
  sectionTitle: { color: '#66715F', fontSize: 8, fontWeight: '700', letterSpacing: 0.6, marginBottom: 5, marginLeft: 2 },
  card: { overflow: 'hidden', paddingHorizontal: 9, paddingVertical: 6, marginBottom: 11, borderRadius: 15, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  cardHeading: { minHeight: 35, flexDirection: 'row', alignItems: 'center', gap: 8 },
  optionIcon: { width: 23, height: 23, alignItems: 'center', justifyContent: 'center', borderRadius: 7, backgroundColor: '#E4EED9' },
  textIcon: { color: colors.dark, fontSize: 13, fontWeight: '800' },
  optionTitle: { flex: 1, color: colors.text, fontSize: 9, fontWeight: '600' },
  fontOptions: { flexDirection: 'row', justifyContent: 'space-between', gap: 5, marginTop: 3, marginBottom: 2 },
  fontOption: { flex: 1, minHeight: 43, alignItems: 'center', justifyContent: 'center', gap: 1, borderRadius: 8, backgroundColor: '#F3F7EB' },
  fontOptionSelected: { backgroundColor: colors.dark },
  fontSample: { color: colors.dark, fontWeight: '700' },
  fontSampleSelected: { color: colors.white },
  fontLabel: { color: '#586450', fontSize: 7 },
  switchRow: { minHeight: 41, flexDirection: 'row', alignItems: 'center', gap: 8 },
  rowDivider: { borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: '#E1EBD8' },
  optionCopy: { flex: 1 },
  optionSubtitle: { color: colors.muted, fontSize: 7, marginTop: 1 },
  errorText: { color: '#8B3030', fontSize: 9, marginBottom: 8 },
  loading: { marginVertical: 28 },
})
