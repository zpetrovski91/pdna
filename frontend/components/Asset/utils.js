import { axios, elements, redux } from 'perun-core'
const { store } = redux
const { alertUser } = elements
import { strcmp, isValidArray } from '../../helpers/utils'
import { logOutAfterInvalidSession, handleErrorResponse } from '../../helpers/handleErrorResponse'
import { ddVerbPath } from '../../config/config'
import { tableName } from './config'

// A helper function for getting values for the category dropdown in the search form
export async function getCategoryDropdown(session, subsector) {
  let url = `${window.server}/${ddVerbPath}`
  url = url.replace('%session', session)
  url = url.replace('%tableName', tableName)
  url = url.replace('%selectedVal', subsector)
  try {
    const res = await axios.get(url)
    if (res.data?.data?.items && isValidArray(res.data.data.items, 1)) {
      const categories = {}
      res.data.data.items.forEach(category => Reflect.set(categories, category.CODE_VALUE, category.LBL_TRANSL))
      store.dispatch({ type: 'GOT_THE_ASSET_CATEGORIES', payload: categories })
    }
  } catch (err) {
    console.error(err)
  }
}

// A helper function for removing selected asset types (assets)
export async function removeAssetTypes(params) {
  const { selectedObjIds, selectedSubsectorValue, session, hashHistory, context, displayAssetForm, reloadGrid } = params
  store.dispatch({ type: 'ASSET_REMOVAL_IS_PENDING' })
  const url = `${window.server}/WsPdna/invalidateAssetType/${session}`
  let data = new URLSearchParams()
  data.append('objectId', selectedObjIds)
  const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
  try {
    const res = await axios(reqConfig)
    if (res.data) {
      if (res.data.type && strcmp(res.data.type, 'error')) {
        store.dispatch({ type: 'ASSET_REMOVAL_FAILED' })
        if (strcmp(res.data.title, 'Invalid session')) {
          logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
        } else {
          handleErrorResponse(res.data, context)
        }
      } else {
        store.dispatch({ type: 'ASSET_REMOVAL_SUCCEEDED' })
        alertUser(true, res.data.type.toLowerCase(), res.data.message)
        displayAssetForm(selectedSubsectorValue)
        if (strcmp(res.data.type, 'success')) {
          reloadGrid()
        }
      }
    }
  } catch (err) {
    store.dispatch({ type: 'ASSET_REMOVAL_FAILED' })
    const { response } = err
    handleErrorResponse(response, context)
  }
}

// A helper function for saving or editing an asset
export async function saveAsset(params) {
  const { url, data, session, hashHistory, context, resetSaveState, reloadGrid, displayForm, selectedSubsectorValue } = params
  const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
  try {
    const res = await axios(reqConfig)
    if (res.data) {
      if (res.data.type && strcmp(res.data.type, 'error')) {
        if (strcmp(res.data.title, 'Invalid session')) {
          logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
        } else {
          handleErrorResponse(res.data, context)
          resetSaveState()
        }
      } else {
        alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => {
          reloadGrid()
          displayForm(selectedSubsectorValue)
        })
        resetSaveState()
      }
    }
  } catch (err) {
    const { response } = err
    handleErrorResponse(response, context)
  }
}
