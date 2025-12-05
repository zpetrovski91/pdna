import { elements, redux } from 'perun-core'
const { alertUser } = elements
const { store, logoutUser } = redux
import { getMainLabel } from './labels'

export function handleErrorResponse(response, context) {
  console.error(response)
  const somethingWentWrongLabel = getMainLabel('something_went_wrong', context)
  const contactTheITAdminLabel = getMainLabel('contact_the_it_admin', context)
  alertUser(true, 'error', response?.title || somethingWentWrongLabel, response?.message || contactTheITAdminLabel)
}

export function logOutAfterInvalidSession(response, message, session, hashHistory, context) {
  console.log(response)
  const url = `${window.server}/SvSecurity/logout/${session}`
  const invalidSessionLabel = getMainLabel('invalid_session', context)
  alertUser(true, 'error', message || invalidSessionLabel)
  store.dispatch(logoutUser(url))
  hashHistory.push('/')
}
