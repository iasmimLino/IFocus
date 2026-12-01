let onSessionExpired = null

export function setSessionExpiredHandler(handler) {
  onSessionExpired = handler
  return () => {
    if (onSessionExpired === handler) onSessionExpired = null
  }
}

export function notifySessionExpired() {
  onSessionExpired?.()
}
