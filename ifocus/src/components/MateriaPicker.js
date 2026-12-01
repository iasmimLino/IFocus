import { useState } from 'react'
import { ScrollView, StyleSheet, Text, TextInput, TouchableOpacity, View } from 'react-native'
import { Ionicons } from '@expo/vector-icons'
import { criarMateria } from '../api/materiasApi'
import { colors } from '../theme/colors'

export default function MateriaPicker({ materias = [], onMateriasChange, selectedId = '', onSelect, disabled = false, compact = false }) {
  const [aberto, setAberto] = useState(false)
  const [adicionando, setAdicionando] = useState(false)
  const [nome, setNome] = useState('')
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)
  const selecionada = selectedId === '' || selectedId == null
    ? undefined
    : materias.find((materia) => String(materia.id ?? materia.materiaId ?? materia.id_materia) === String(selectedId))

  async function handleAdicionar() {
    if (!nome.trim()) {
      setErro('Informe o nome da matéria.')
      return
    }

    setSalvando(true)
    setErro('')
    try {
      const materia = await criarMateria(nome)
      const id = materia.id ?? materia.materiaId ?? materia.id_materia
      if (id == null) throw new Error('O servidor não retornou o identificador da matéria.')
      onMateriasChange([...materias, materia])
      onSelect(id)
      setNome('')
      setAdicionando(false)
      setAberto(false)
    } catch (e) {
      setErro(e.message || 'Não foi possível cadastrar a matéria.')
    } finally {
      setSalvando(false)
    }
  }

  return (
    <View style={[styles.container, compact && styles.compactContainer]}>
      <View style={[styles.header, compact && styles.compactHeader]}>
        <Text style={[styles.label, compact && styles.compactLabel]}>Matéria</Text>
        <TouchableOpacity
          style={[styles.selectButton, compact && styles.compactSelectButton]}
          onPress={() => setAberto((valor) => !valor)}
          disabled={disabled}
          accessibilityRole="button"
          accessibilityState={{ expanded: aberto }}
        >
          <Text style={[styles.selectText, compact && styles.compactSelectText]} numberOfLines={1}>
            {selectedId === null ? 'Sem matéria' : selecionada?.nome ?? 'Selecionar'}
          </Text>
          <Ionicons name={aberto ? 'chevron-up' : 'chevron-down'} size={compact ? 12 : 16} color={colors.white} />
        </TouchableOpacity>
      </View>

      {aberto && !disabled && (
        <ScrollView
          style={[styles.options, compact && styles.compactOptions]}
          nestedScrollEnabled
          keyboardShouldPersistTaps="handled"
        >
          <TouchableOpacity style={styles.option} onPress={() => { onSelect(null); setAberto(false) }}>
            <Text style={[styles.optionText, compact && styles.compactOptionText]}>Sem matéria</Text>
          </TouchableOpacity>
          {materias.map((materia) => {
            const id = materia.id ?? materia.materiaId ?? materia.id_materia
            if (id == null) return null
            return (
              <TouchableOpacity key={String(id)} style={styles.option} onPress={() => { onSelect(id); setAberto(false) }}>
                <Text style={[styles.optionText, compact && styles.compactOptionText, String(selectedId) === String(id) && styles.selectedText]}>{materia.nome}</Text>
              </TouchableOpacity>
            )
          })}
        </ScrollView>
      )}

      {!disabled && (
        <TouchableOpacity style={[styles.addButton, compact && styles.compactAddButton]} onPress={() => { setAdicionando((valor) => !valor); setErro('') }}>
          <Ionicons name="add" size={compact ? 13 : 16} color={colors.dark2} />
          <Text style={[styles.addText, compact && styles.compactAddText]}>Adicionar matéria</Text>
        </TouchableOpacity>
      )}

      {adicionando && !disabled && (
        <View style={styles.addRow}>
          <TextInput
            style={styles.input}
            placeholder="Nome da matéria"
            placeholderTextColor={colors.muted}
            value={nome}
            onChangeText={setNome}
            maxLength={160}
            onSubmitEditing={handleAdicionar}
            returnKeyType="done"
          />
          <TouchableOpacity style={styles.saveButton} onPress={handleAdicionar} disabled={salvando}>
            <Ionicons name={salvando ? 'time-outline' : 'checkmark'} size={19} color={colors.white} />
          </TouchableOpacity>
        </View>
      )}
      {!!erro && <Text style={styles.error}>{erro}</Text>}
    </View>
  )
}

const styles = StyleSheet.create({
  container: { marginBottom: 14 },
  compactContainer: { marginBottom: 6 },
  header: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', marginBottom: 8 },
  compactHeader: { marginBottom: 3 },
  label: { color: colors.text, fontWeight: '600' },
  compactLabel: { fontSize: 9 },
  selectButton: { minWidth: 120, maxWidth: '68%', flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 10, backgroundColor: colors.dark2, borderRadius: 8, paddingVertical: 8, paddingHorizontal: 12 },
  compactSelectButton: { minWidth: 96, paddingVertical: 5, paddingHorizontal: 8, borderRadius: 7 },
  selectText: { color: colors.white, fontWeight: '600', flexShrink: 1 },
  compactSelectText: { fontSize: 9 },
  options: { maxHeight: 144, flexGrow: 0, borderWidth: 1, borderColor: '#d4ddcc', borderRadius: 8, backgroundColor: '#fff', marginBottom: 6 },
  compactOptions: { maxHeight: 100 },
  option: { minHeight: 36, justifyContent: 'center', paddingHorizontal: 12, borderBottomWidth: StyleSheet.hairlineWidth, borderBottomColor: '#d4ddcc' },
  optionText: { color: colors.text, fontSize: 13 },
  compactOptionText: { fontSize: 10 },
  selectedText: { fontWeight: '700', color: colors.dark2 },
  addButton: { minHeight: 32, flexDirection: 'row', alignItems: 'center', alignSelf: 'flex-start' },
  compactAddButton: { minHeight: 22 },
  addText: { color: colors.dark2, fontSize: 12, fontWeight: '600' },
  compactAddText: { fontSize: 9 },
  addRow: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  input: { flex: 1, minHeight: 40, borderWidth: 1, borderColor: '#d4ddcc', borderRadius: 7, paddingHorizontal: 10, color: colors.text, backgroundColor: '#fff' },
  saveButton: { width: 40, height: 40, alignItems: 'center', justifyContent: 'center', borderRadius: 7, backgroundColor: colors.dark2 },
  error: { color: '#a33', fontSize: 12, marginTop: 5 },
})