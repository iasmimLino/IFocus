import { createNativeStackNavigator } from '@react-navigation/native-stack'
import LoginScreen from '../screens/LoginScreen'
import CriarContaScreen from '../screens/CriarContaScreen'
import RecuperarSenhaScreen from '../screens/RecuperarSenhaScreen'
import MainTabs from './MainTabs'
import CalendarioScreen from '../screens/CalendarioScreen'
import PerfilScreen from '../screens/PerfilScreen'
import InformacoesPerfilScreen from '../screens/InformacoesPerfilScreen'
import NotificacoesScreen from '../screens/NotificacoesScreen'
import ConfigNotificacoesScreen from '../screens/ConfigNotificacoesScreen'
import ConfiguracoesScreen from '../screens/ConfiguracoesScreen'
import AcessibilidadeScreen from '../screens/AcessibilidadeScreen'
import TutorialScreen from '../screens/TutorialScreen'
import SuporteScreen from '../screens/SuporteScreen'
import { useAuth } from '../auth/AuthContext'

const Stack = createNativeStackNavigator()

export default function RootNavigator({ erroInicial }) {
  const { usuario } = useAuth()

  return (
    <Stack.Navigator
      key={usuario ? 'autenticado' : 'publico'}
      screenOptions={{ headerShown: false }}
    >
      {usuario ? (
        <>
          <Stack.Screen name="MainTabs" component={MainTabs} />
          <Stack.Screen name="Calendario" component={CalendarioScreen} />
          <Stack.Screen name="Perfil" component={PerfilScreen} />
          <Stack.Screen name="InformacoesPerfil" component={InformacoesPerfilScreen} />
          <Stack.Screen name="Notificacoes" component={NotificacoesScreen} />
          <Stack.Screen name="Configuracoes" component={ConfiguracoesScreen} />
          <Stack.Screen name="Acessibilidade" component={AcessibilidadeScreen} />
          <Stack.Screen name="Tutorial" component={TutorialScreen} />
          <Stack.Screen name="Suporte" component={SuporteScreen} />
          <Stack.Screen name="ConfigNotificacoes" component={ConfigNotificacoesScreen} />
        </>
      ) : (
        <>
          <Stack.Screen name="Login" component={LoginScreen} initialParams={{ erroInicial }} />
          <Stack.Screen name="CriarConta" component={CriarContaScreen} />
          <Stack.Screen name="RecuperarSenha" component={RecuperarSenhaScreen} />
        </>
      )}
    </Stack.Navigator>
  )
}
