import { axios, redux } from 'perun-core'
const { store } = redux
import { strcmp, isValidArray } from '../helpers/utils'
import { handleErrorResponse, logOutAfterInvalidSession } from './handleErrorResponse'

export async function getGroupsPerUser(session, hashHistory, context) {
  store.dispatch({ type: 'GETTING_THE_PERMISSIONS' })
  const verbPath = `WsPdna/getAllLinkedUserGroupsPerUser/${session}`
  const url = `${window.server}/${verbPath}`
  try {
    const res = await axios.get(url)
    if (res.data.type && strcmp(res.data.type, 'error')) {
      if (strcmp(res.data.title, 'Invalid session')) {
        logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
      } else {
        handleErrorResponse(res.data, context)
      }
    } else {
      if (res.data.data && isValidArray(res.data.data, 1)) {
        let groups = []
        res.data.data.forEach(group => groups.push(group.GROUP_NAME))
        store.dispatch({ type: 'GOT_THE_GROUPS_PER_USER', payload: { groups } })
      }
    }
  } catch (err) {
    store.dispatch({ type: 'FAILED_TO_GET_THE_PERMISSIONS' })
    const { response } = err
    handleErrorResponse(response, context)
  }
}

export async function checkIfUserIsAdmin(session, hashHistory, context) {
  store.dispatch({ type: 'GETTING_THE_PERMISSIONS' })
  const verbPath = `WsPdna/checkIfUserHasAdmGroup/${session}`
  const url = `${window.server}/${verbPath}`
  try {
    const res = await axios.get(url)
    if (res.data.type && strcmp(res.data.type, 'error')) {
      if (strcmp(res.data.title, 'Invalid session')) {
        logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
      } else {
        handleErrorResponse(res.data, context)
      }
    } else {
      if (res.data.data && isValidArray(res.data.data, 1)) {
        res.data.data.forEach(item => {
          if (strcmp(typeof item, 'object')) {
            let cardTitles = ['disaster', 'assets', 'entity', 'claim', 'reports']
            const filteredKeys = Object.keys(item).filter(k => strcmp(k, 'ADMINISTRATORS'))
            const filteredValues = Object.values(item).filter(v => strcmp(v, 'true'))
            if (isValidArray(filteredKeys, 1) && isValidArray(filteredValues, 1)) {
              cardTitles.push('console')
            }
            store.dispatch({ type: 'GOT_THE_CARDS', payload: { cardTitles } })
          }
        })
      }
    }
  } catch (err) {
    store.dispatch({ type: 'FAILED_TO_GET_THE_PERMISSIONS' })
    const { response } = err
    handleErrorResponse(response, context)
  }
}

export async function getCards(session, context) {
  store.dispatch({ type: 'GETTING_THE_PERMISSIONS' })
  const verbPath = `WsPdna/getConfigModuleCardsPerUserGroup/${session}`
  const url = `${window.server}/${verbPath}`
  try {
    const res = await axios.get(url)
    if (isValidArray(res.data?.data, 1)) {
      const cardTitles = res.data.data
      store.dispatch({ type: 'GOT_THE_CARDS', payload: { cardTitles } })
    } else {
      store.dispatch({ type: 'GOT_THE_CARDS', payload: { cardTitles: [] } })
    }
  } catch (err) {
    store.dispatch({ type: 'FAILED_TO_GET_THE_PERMISSIONS' })
    const { response } = err
    handleErrorResponse(response, context)
  }
}
