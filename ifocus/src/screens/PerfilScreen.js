import { useCallback, useState } from 'react'
import { useFocusEffect } from '@react-navigation/native'
import { ActivityIndicator, Alert, Image, Modal, Platform, ScrollView, StyleSheet, Text, TextInput, TouchableOpacity, View } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import * as ImagePicker from 'expo-image-picker'
import { File, Paths } from 'expo-file-system'
import Header from '../components/Header'
import { atualizarPerfil, buscarFotoPerfil, buscarPerfil, salvarFotoPerfil } from '../api/profileApi'
import { colors } from '../theme/colors'

export default function PerfilScreen({ navigation }) {
  const [perfil, setPerfil] = useState(null)
  const [fotoPerfilUri, setFotoPerfilUri] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [salvando, setSalvando] = useState(false)
  const [mensagem, setMensagem] = useState('')
  const [campoModal, setCampoModal] = useState('')
  const [valorModal, setValorModal] = useState('')

  useFocusEffect(useCallback(() => {
    let ativo = true
    setCarregando(true)
    buscarPerfil()
      .then(async (dados) => {
        if (!ativo) return
        const usuario = dados || {}
        setPerfil(usuario)
        setFotoPerfilUri(await buscarFotoPerfil(usuario))
      })
      .catch(() => {
        if (!ativo) return
        setPerfil({})
        setMensagem('Não foi possível carregar o perfil.')
      })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, []))

  async function selecionarFoto() {
    try {
      const permissao = await ImagePicker.requestMediaLibraryPermissionsAsync()
      if (!permissao.granted) {
        Alert.alert('Permissão necessária', 'Permita o acesso às fotos para escolher uma imagem de perfil.')
        return
      }

      const resultado = await ImagePicker.launchImageLibraryAsync({
        mediaTypes: ['images'],
        allowsEditing: true,
        aspect: [1, 1],
        quality: 0.85,
      })
      if (resultado.canceled || !resultado.assets?.[0]) return

      const imagem = resultado.assets[0]
      let uri = imagem.uri
      if (Platform.OS !== 'web') {
        const extensaoInformada = imagem.fileName?.split('.').pop()?.toLowerCase() || 'jpg'
        const extensao = /^[a-z0-9]{1,5}$/.test(extensaoInformada) ? extensaoInformada : 'jpg'
        const destino = new File(Paths.document, `perfil-${Date.now()}.${extensao}`)
        new File(imagem.uri).copy(destino)
        uri = destino.uri
      }

      await salvarFotoPerfil(uri, perfil)
      setFotoPerfilUri(uri)
    } catch {
      Alert.alert('Erro', 'Não foi possível selecionar ou salvar essa foto.')
    }
  }

  async function removerFoto() {
    try {
      if (fotoPerfilUri && Platform.OS !== 'web') {
        const arquivo = new File(fotoPerfilUri)
        if (arquivo.exists && arquivo.uri.startsWith(Paths.document.uri)) arquivo.delete()
      }
      await salvarFotoPerfil(null, perfil)
      setFotoPerfilUri(null)
    } catch {
      Alert.alert('Erro', 'Não foi possível remover a foto de perfil.')
    }
  }

  function abrirCampo(campo, valorAtual) {
    setCampoModal(campo)
    setValorModal(valorAtual || '')
  }

  function confirmarCampo() {
    setPerfil((atual) => ({ ...atual, [campoModal]: valorModal.trim() }))
    setCampoModal('')
    setValorModal('')
  }

  async function salvarAlteracoes() {
    setMensagem('')
    setSalvando(true)
    try {
      const campos = {
        nomeCompleto: (perfil.nomeCompleto || '').trim(),
        cidade: (perfil.cidade || '').trim(),
        curso: (perfil.curso || '').trim(),
        campus: (perfil.campus || '').trim(),
      }
      const atualizado = await atualizarPerfil(campos)
      setPerfil({ ...campos, ...atualizado })
      setMensagem(atualizado.localOnly
        ? 'Perfil salvo somente neste dispositivo durante o desenvolvimento.'
        : 'Alterações salvas.')
    } catch {
      setMensagem('Não foi possível salvar as alterações do perfil.')
    } finally {
      setSalvando(false)
    }
  }

  const campoModalTitulo = campoModal === 'curso' ? 'Curso' : 'Campus'

  return (
    <View style={styles.screen}>
      <Header
        navigation={navigation}
        showBack
        compact
        title="Meu perfil"
        showRightAction={false}
        onBackPress={() => navigation.navigate('MainTabs', { screen: 'Painel' })}
      />
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View style={styles.profileCard}>
          <View style={styles.cover}>
            <View style={styles.coverShapeLeft} />
            <View style={styles.coverShapeRight} />
            <View style={styles.coverShapeTop} />
          </View>
          <View style={styles.identity}>
            <View style={styles.avatarWrap}>
              <TouchableOpacity onPress={selecionarFoto} disabled={carregando || !perfil} accessibilityRole="button" accessibilityLabel="Escolher foto de perfil">
                <View style={styles.avatar}>
                  {fotoPerfilUri
                    ? <Image source={{ uri: fotoPerfilUri }} style={styles.avatarImage} />
                    : <Ionicons name="person-outline" size={27} color="#DCE9D1" />}
                </View>
              </TouchableOpacity>
              <TouchableOpacity style={styles.avatarEdit} onPress={selecionarFoto} disabled={carregando || !perfil} accessibilityRole="button" accessibilityLabel="Alterar foto de perfil">
                <Ionicons name="camera-outline" size={13} color={colors.dark} />
              </TouchableOpacity>
            </View>
            <Text style={styles.profileName} numberOfLines={1}>{perfil?.nomeCompleto?.trim() || 'Seu nome'}</Text>
            <View style={styles.studentBadge}>
              <Ionicons name="school" size={9} color={colors.dark} />
              <Text style={styles.studentBadgeText}>Estudante</Text>
            </View>
            {!!fotoPerfilUri && (
              <TouchableOpacity onPress={removerFoto} accessibilityRole="button">
                <Text style={styles.removePhotoText}>Remover foto</Text>
              </TouchableOpacity>
            )}
          </View>
        </View>

        {carregando ? (
          <ActivityIndicator color={colors.dark} style={styles.loading} />
        ) : (
          <>
            <Text style={styles.sectionTitle}>DADOS PESSOAIS</Text>
            <View style={styles.formCard}>
              <Text style={styles.fieldLabel}>Nome completo</Text>
              <View style={styles.inputWrap}>
                <Ionicons name="person-outline" size={15} color="#82917B" />
                <TextInput
                  style={styles.input}
                  placeholder="Seu nome"
                  placeholderTextColor="#9AA691"
                  value={perfil?.nomeCompleto || ''}
                  onChangeText={(valor) => setPerfil((atual) => ({ ...atual, nomeCompleto: valor }))}
                  autoCapitalize="words"
                  accessibilityLabel="Nome completo"
                />
              </View>

              <Text style={styles.fieldLabel}>Cidade - Estado</Text>
              <View style={styles.inputWrap}>
                <Ionicons name="location-outline" size={15} color="#82917B" />
                <TextInput
                  style={styles.input}
                  placeholder="Sua cidade - UF"
                  placeholderTextColor="#9AA691"
                  value={perfil?.cidade || ''}
                  onChangeText={(valor) => setPerfil((atual) => ({ ...atual, cidade: valor }))}
                  autoCapitalize="words"
                  accessibilityLabel="Cidade e estado"
                />
              </View>
            </View>

            <Text style={styles.sectionTitle}>ACADÊMICO</Text>
            <View style={styles.formCard}>
              <Text style={styles.fieldLabel}>Curso</Text>
              <TouchableOpacity
                style={styles.selectField}
                onPress={() => abrirCampo('curso', perfil?.curso)}
                accessibilityRole="button"
                accessibilityLabel="Selecionar curso"
              >
                <Ionicons name="school-outline" size={15} color="#82917B" />
                <Text style={[styles.selectText, !perfil?.curso && styles.placeholder]} numberOfLines={1}>
                  {perfil?.curso || 'Selecione seu curso'}
                </Text>
                <Ionicons name="chevron-down" size={15} color="#82917B" />
              </TouchableOpacity>

              <Text style={styles.fieldLabel}>Campus</Text>
              <TouchableOpacity
                style={styles.selectField}
                onPress={() => abrirCampo('campus', perfil?.campus)}
                accessibilityRole="button"
                accessibilityLabel="Selecionar campus"
              >
                <Ionicons name="business-outline" size={15} color="#82917B" />
                <Text style={[styles.selectText, !perfil?.campus && styles.placeholder]} numberOfLines={1}>
                  {perfil?.campus || 'Selecione seu campus'}
                </Text>
                <Ionicons name="chevron-down" size={15} color="#82917B" />
              </TouchableOpacity>
            </View>

            {!!mensagem && <Text style={perfil?.localOnly ? styles.localNotice : styles.feedback}>{mensagem}</Text>}
            <TouchableOpacity
              style={[styles.saveButton, (salvando || !perfil) && styles.disabledButton]}
              onPress={salvarAlteracoes}
              disabled={salvando || !perfil}
              accessibilityRole="button"
            >
              <Ionicons name="checkmark-circle-outline" size={16} color={colors.white} />
              <Text style={styles.saveButtonText}>{salvando ? 'Salvando...' : 'Salvar alterações'}</Text>
            </TouchableOpacity>

            <TouchableOpacity
              onPress={() => navigation.navigate('InformacoesPerfil')}
              style={styles.moreInfoButton}
              accessibilityRole="button"
            >
              <Text style={styles.moreInfoText}>Outras informações da conta</Text>
            </TouchableOpacity>
          </>
        )}
      </ScrollView>

      <Modal visible={Boolean(campoModal)} transparent animationType="fade" onRequestClose={() => setCampoModal('')}>
        <View style={styles.modalBackdrop}>
          <View style={styles.modalCard}>
            <Text style={styles.modalTitle}>Informe {campoModalTitulo.toLocaleLowerCase('pt-BR')}</Text>
            <TextInput
              style={styles.modalInput}
              value={valorModal}
              onChangeText={setValorModal}
              placeholder={`Nome do ${campoModalTitulo.toLocaleLowerCase('pt-BR')}`}
              placeholderTextColor="#9AA691"
              autoCapitalize="words"
              autoFocus
            />
            <View style={styles.modalActions}>
              <TouchableOpacity onPress={() => setCampoModal('')} style={styles.modalAction}>
                <Text style={styles.cancelText}>Cancelar</Text>
              </TouchableOpacity>
              <TouchableOpacity onPress={confirmarCampo} style={[styles.modalAction, styles.confirmAction]}>
                <Text style={styles.confirmText}>Confirmar</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </View>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  content: { flexGrow: 1, paddingHorizontal: 16, paddingTop: 1, paddingBottom: 22 },
  profileCard: { overflow: 'hidden', marginBottom: 12, borderRadius: 18, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  cover: { height: 66, overflow: 'hidden', backgroundColor: '#E4EED9' },
  coverShapeLeft: { position: 'absolute', width: 63, height: 45, left: -24, bottom: -27, borderRadius: 40, backgroundColor: '#CDE1BB' },
  coverShapeRight: { position: 'absolute', width: 105, height: 66, right: -28, top: -24, borderRadius: 55, backgroundColor: '#C5DDAF' },
  coverShapeTop: { position: 'absolute', width: 34, height: 34, right: '42%', top: 12, borderRadius: 17, backgroundColor: '#B6D59F' },
  identity: { alignItems: 'center', paddingHorizontal: 14, paddingBottom: 10 },
  avatarWrap: { position: 'relative', marginTop: -29, marginBottom: 3, padding: 3, borderRadius: 35, backgroundColor: colors.white },
  avatar: { width: 54, height: 54, alignItems: 'center', justifyContent: 'center', overflow: 'hidden', borderRadius: 27, backgroundColor: colors.dark },
  avatarImage: { width: '100%', height: '100%' },
  avatarEdit: { position: 'absolute', right: 0, bottom: 1, width: 21, height: 21, alignItems: 'center', justifyContent: 'center', borderRadius: 11, backgroundColor: colors.white, borderWidth: 1, borderColor: '#DDE8D4' },
  profileName: { maxWidth: '100%', marginTop: 1, color: colors.dark, fontSize: 13, fontWeight: '700' },
  studentBadge: { flexDirection: 'row', alignItems: 'center', gap: 3, paddingHorizontal: 7, paddingVertical: 2, marginTop: 3, borderRadius: 8, backgroundColor: '#E4EED9' },
  studentBadgeText: { color: colors.dark, fontSize: 7, fontWeight: '600' },
  removePhotoText: { marginTop: 4, color: colors.muted, fontSize: 8, fontWeight: '600' },
  sectionTitle: { color: '#66715F', fontSize: 8, fontWeight: '700', letterSpacing: 0.6, marginBottom: 5, marginLeft: 2 },
  formCard: { padding: 9, marginBottom: 10, borderRadius: 16, backgroundColor: colors.white, borderWidth: 1, borderColor: '#E1EBD8' },
  fieldLabel: { color: colors.text, fontSize: 8, fontWeight: '600', marginBottom: 4 },
  inputWrap: { minHeight: 34, flexDirection: 'row', alignItems: 'center', gap: 7, paddingHorizontal: 9, marginBottom: 7, borderRadius: 10, backgroundColor: '#F3F7EB', borderWidth: 1, borderColor: '#E0EBD5' },
  input: { flex: 1, minHeight: 34, paddingVertical: 5, color: colors.text, fontSize: 9 },
  selectField: { minHeight: 34, flexDirection: 'row', alignItems: 'center', gap: 7, paddingHorizontal: 9, marginBottom: 7, borderRadius: 10, backgroundColor: '#F3F7EB', borderWidth: 1, borderColor: '#E0EBD5' },
  selectText: { flex: 1, color: colors.text, fontSize: 9 },
  placeholder: { color: '#9AA691' },
  saveButton: { minHeight: 38, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 6, marginTop: 1, borderRadius: 10, backgroundColor: colors.dark },
  disabledButton: { opacity: 0.6 },
  saveButtonText: { color: colors.white, fontSize: 9, fontWeight: '700' },
  feedback: { color: '#8B3030', fontSize: 9, textAlign: 'center', marginBottom: 7 },
  localNotice: { color: colors.muted, fontSize: 8, textAlign: 'center', marginBottom: 7 },
  moreInfoButton: { alignSelf: 'center', paddingVertical: 8 },
  moreInfoText: { color: colors.muted, fontSize: 8, textDecorationLine: 'underline' },
  loading: { marginTop: 28 },
  modalBackdrop: { flex: 1, justifyContent: 'center', padding: 24, backgroundColor: 'rgba(20,35,18,0.38)' },
  modalCard: { padding: 16, borderRadius: 16, backgroundColor: colors.bg },
  modalTitle: { color: colors.dark, fontSize: 13, fontWeight: '700', marginBottom: 10 },
  modalInput: { minHeight: 42, paddingHorizontal: 11, borderRadius: 10, color: colors.text, backgroundColor: colors.white, borderWidth: 1, borderColor: '#DCE7D2' },
  modalActions: { flexDirection: 'row', justifyContent: 'flex-end', gap: 8, marginTop: 12 },
  modalAction: { paddingHorizontal: 12, paddingVertical: 9, borderRadius: 9 },
  confirmAction: { backgroundColor: colors.dark },
  cancelText: { color: colors.muted, fontSize: 10, fontWeight: '600' },
  confirmText: { color: colors.white, fontSize: 10, fontWeight: '700' },
})
