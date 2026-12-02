/**
 * Falha o build se EXPO_PUBLIC_API_URL nao for uma URL HTTPS publica valida.
 * Roda automaticamente no EAS Build (script "eas-build-post-install") e manualmente com:
 *   EXPO_PUBLIC_API_URL=https://seu-app.fly.dev/api npm run check:api
 * Impede gerar um APK que aponte para localhost, emulador, rede local ou para o placeholder.
 */
const url = (process.env.EXPO_PUBLIC_API_URL || '').trim()
const problemas = []

if (!url) {
  problemas.push('EXPO_PUBLIC_API_URL nao esta definida (defina em eas.json > build > <perfil> > env).')
} else {
  if (!/^https:\/\//i.test(url)) problemas.push('precisa comecar com https://')
  if (/localhost|127\.0\.0\.1|10\.0\.2\.2|192\.168\.|10\.\d+\.\d+\.\d+|TROQUE/i.test(url)) {
    problemas.push('aponta para endereco local ou ainda contem o placeholder TROQUE-ESTE-NOME')
  }
  if (!/\/api\/?$/.test(url)) problemas.push('deve terminar com /api')
}

if (problemas.length > 0) {
  console.error('\n[iFocus] URL da API invalida: ' + (url || '(vazia)'))
  problemas.forEach((p) => console.error('  - ' + p))
  console.error('\nCorrija o valor em eas.json e rode o build novamente.\n')
  process.exit(1)
}

console.log('[iFocus] URL da API OK: ' + url)
