import 'react-native-gesture-handler'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { View, ActivityIndicator } from 'react-native'
import { NavigationContainer } from '@react-navigation/native'
import { StatusBar } from 'expo-status-bar'
import { SafeAreaProvider } from 'react-native-safe-area-context'
import RootNavigator from './src/navigation/RootNavigator'
import { restaurarSessao, logout } from './src/api/authApi'
import { setSessionExpiredHandler } from './src/api/authEvents'
import { AuthContext } from './src/auth/AuthContext'
import { colors } from './src/theme/colors'

export default function App() {
  const [usuario, setUsuario] = useState(null)
  const [pronto, setPronto] = useState(false)
  const [erroInicial, setErroInicial] = useState('')

  useEffect(() => {
    let ativo = true
    restaurarSessao()
      .then((sessao) => {
        if (ativo) setUsuario(sessao)
      })
      .catch((error) => {
        if (ativo) setErroInicial(error.message)
      })
      .finally(() => {
        if (ativo) setPronto(true)
      })
    return () => { ativo = false }
  }, [])

  useEffect(() => setSessionExpiredHandler(() => {
    if (!usuario) return
    setUsuario(null)
    setErroInicial('Sua sessão expirou. Entre novamente para continuar.')
  }), [usuario])

  const encerrarSessao = useCallback(async () => {
    try {
      await logout()
    } finally {
      setUsuario(null)
    }
  }, [])
  const authValue = useMemo(() => ({ usuario, setUsuario, encerrarSessao }), [usuario, encerrarSessao])

  if (!pronto) {
    return (
      <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center', backgroundColor: colors.bg }}>
        <ActivityIndicator size="large" color={colors.dark2} />
      </View>
    )
  }

  return (
    <SafeAreaProvider>
      <AuthContext.Provider value={authValue}>
        <StatusBar style="dark" />
        <NavigationContainer>
          <RootNavigator erroInicial={erroInicial} />
        </NavigationContainer>
      </AuthContext.Provider>
    </SafeAreaProvider>
  )
}
