import { useMemo, useState } from 'react'
import { Alert, Image, Linking, ScrollView, StyleSheet, Text, TextInput, TouchableOpacity, View } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import Header from '../components/Header'
import { colors } from '../theme/colors'

const mascote = require('../../assets/Foca Acenando.png')
const PERGUNTAS = [
  {
    id: 'pomodoro',
    pergunta: 'Como funciona o Pomodoro?',
    resposta: 'Você estuda em etapas de foco intercaladas com pausas. Ajuste os tempos antes de iniciar uma sessão.',
  },
  {
    id: 'tarefa',
    pergunta: 'Como adiciono uma tarefa ou evento?',
    resposta: 'Use o botão + do Cronograma para criar um evento ou o botão + do Kanban para adicionar uma tarefa ao quadro.',
  },
  {
    id: 'perfil',
    pergunta: 'Posso mudar meu curso e campus?',
    resposta: 'Sim. Abra Perfil no menu lateral, edite os campos acadêmicos e salve as alterações.',
  },
  {
    id: 'senha',
    pergunta: 'Esqueci minha senha, e agora?',
    resposta: 'Na tela de acesso, selecione “Esqueci minha senha” para iniciar o fluxo de recuperação.',
  },
]

export default function SuporteScreen({ navigation }) {
  const [busca, setBusca] = useState('')
  const [perguntaAberta, setPerguntaAberta] = useState('pomodoro')
  const perguntasFiltradas = useMemo(() => {
    const termo = busca.trim().toLowerCase()
    return termo
      ? PERGUNTAS.filter((item) => `${item.pergunta} ${item.resposta}`.toLowerCase().includes(termo))
      : PERGUNTAS
  }, [busca])

  async function abrirEmail(assunto) {
    try {
      await Linking.openURL(`mailto:?subject=${encodeURIComponent(assunto)}`)
    } catch {
      Alert.alert('E-mail indisponível', 'Não foi possível abrir um aplicativo de e-mail neste dispositivo.')
    }
  }

  return (
    <View style={styles.screen}>
      <Header navigation={navigation} showBack compact title="Suporte" showRightAction={false} showRightPlaceholder={false} />
      <ScrollView contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled" showsVerticalScrollIndicator={false}>
        <View style={styles.hero}>
          <View style={styles.heroCopy}>
            <Text style={styles.heroTitle}>Como podemos ajudar?</Text>
            <Text style={styles.heroSubtitle}>Tire suas dúvidas ou fale com a nossa equipe.</Text>
          </View>
          <Image source={mascote} style={styles.mascot} resizeMode="contain" accessibilityLabel="Mascote iFocus" />
        </View>

        <View style={styles.searchBox}>
          <Ionicons name="search-outline" size={15} color="#7B8975" />
          <TextInput
            style={styles.searchInput}
            placeholder="Buscar uma dúvida"
            placeholderTextColor="#8B9984"
            value={busca}
            onChangeText={setBusca}
            returnKeyType="search"
            accessibilityLabel="Buscar perguntas frequentes"
          />
          {!!busca && (
            <TouchableOpacity onPress={() => setBusca('')} accessibilityRole="button" accessibilityLabel="Limpar busca">
              <Ionicons name="close-circle" size={15} color="#8B9984" />
            </TouchableOpacity>
          )}
        </View>

        <Text style={styles.sectionTitle}>FALE CONOSCO</Text>
        <View style={styles.contactCards}>
          <TouchableOpacity
            style={styles.contactCard}
            onPress={() => abrirEmail('Ajuda com o iFocus')}
            accessibilityRole="button"
            accessibilityLabel="Abrir rascunho de e-mail para o suporte"
          >
            <View style={styles.contactIcon}>
              <Ionicons name="mail-outline" size={15} color={colors.dark} />
            </View>
            <Text style={styles.contactTitle}>Preparar e-mail</Text>
            <Text style={styles.contactSubtitle}>Tire dúvidas sobre o app</Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={styles.contactCard}
            onPress={() => abrirEmail('Reportar problema no iFocus')}
            accessibilityRole="button"
            accessibilityLabel="Reportar problema"
          >
            <View style={[styles.contactIcon, styles.reportIcon]}>
              <Ionicons name="warning-outline" size={15} color="#C74B43" />
            </View>
            <Text style={styles.contactTitle}>Reportar problema</Text>
            <Text style={styles.contactSubtitle}>Conte o que aconteceu</Text>
          </TouchableOpacity>
        </View>

        <Text style={styles.sectionTitle}>PERGUNTAS FREQUENTES</Text>
        <View style={styles.faqCard}>
          {perguntasFiltradas.length ? perguntasFiltradas.map((item, indice) => {
            const expandida = perguntaAberta === item.id
            return (
              <View key={item.id} style={indice > 0 && styles.faqDivider}>
                <TouchableOpacity
                  style={styles.faqQuestion}
                  onPress={() => setPerguntaAberta(expandida ? null : item.id)}
                  accessibilityRole="button"
                  accessibilityState={{ expanded: expandida }}
                >
                  <Text style={styles.questionText}>{item.pergunta}</Text>
                  <View style={[styles.chevron, expandida && styles.chevronActive]}>
                    <Ionicons name={expandida ? 'chevron-up' : 'chevron-down'} size={12} color={expandida ? colors.white : colors.dark} />
                  </View>
                </TouchableOpacity>
                {expandida && <Text style={styles.answerText}>{item.resposta}</Text>}
              </View>
            )
          }) : (
            <Text style={styles.noResults}>Nenhuma dúvida encontrada. Tente outra busca.</Text>
          )}
        </View>
      </ScrollView>
    </View>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: 16, paddingTop: 3, paddingBottom: 24 },
  hero: { minHeight: 82, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8, paddingHorizontal: 11, paddingVertical: 7, marginBottom: 9, borderRadius: 16, backgroundColor: '#E4EED9' },
  heroCopy: { flex: 1 },
  heroTitle: { color: colors.dark, fontSize: 11, fontWeight: '700' },
  heroSubtitle: { color: '#596653', fontSize: 8, lineHeight: 12, marginTop: 3 },
  mascot: { width: 68, height: 68, transform: [{ scale: 0.96 }] },
  searchBox: { minHeight: 34, flexDirection: 'row', alignItems: 'center', gap: 7, paddingHorizontal: 9, marginBottom: 13, borderRadius: 10, backgroundColor: colors.bg, borderWidth: 1, borderColor: '#DFE9D7' },
  searchInput: { flex: 1, minHeight: 32, paddingVertical: 4, color: colors.text, fontSize: 9 },
  sectionTitle: { color: '#66715F', fontSize: 8, fontWeight: '700', letterSpacing: 0.6, marginBottom: 5, marginLeft: 2 },
  contactCards: { flexDirection: 'row', justifyContent: 'space-between', gap: 8, marginBottom: 12 },
  contactCard: { flex: 1, minHeight: 76, justifyContent: 'center', paddingHorizontal: 9, paddingVertical: 7, borderRadius: 13, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  contactIcon: { width: 23, height: 23, alignItems: 'center', justifyContent: 'center', marginBottom: 4, borderRadius: 7, backgroundColor: '#E4EED9' },
  reportIcon: { backgroundColor: '#FCE6E4' },
  contactTitle: { color: colors.text, fontSize: 8, fontWeight: '700' },
  contactSubtitle: { color: colors.muted, fontSize: 7, marginTop: 2 },
  faqCard: { overflow: 'hidden', paddingHorizontal: 9, borderRadius: 14, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  faqQuestion: { minHeight: 37, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 },
  questionText: { flex: 1, color: colors.text, fontSize: 8, fontWeight: '600' },
  chevron: { width: 18, height: 18, alignItems: 'center', justifyContent: 'center', borderRadius: 9, backgroundColor: '#E4EED9' },
  chevronActive: { backgroundColor: colors.dark },
  faqDivider: { borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: '#E1EBD8' },
  answerText: { color: '#505A4D', fontSize: 8, lineHeight: 13, paddingBottom: 9 },
  noResults: { color: colors.muted, fontSize: 8, textAlign: 'center', paddingVertical: 14 },
})
