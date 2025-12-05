import { axios, redux } from 'perun-core'
const { store } = redux
import { pairCalculationsWithAssetTypes } from './Calculation/utils'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { strcmp, isValidArray } from '../../helpers/utils'
import { getTableLabel } from '../../helpers/labels'

export function getAssetTypePerAssetClaim(assetTypes, assetClaims, session, calculations) {
  store.dispatch({ type: 'GETTING_THE_ASSET_TYPE_PER_ASSET_CLAIM' })
  const tableName = 'ASSET_TYPE'
  let assetClaimWithAssetTypesArr = []
  assetTypes.forEach((assetType, i) => {
    const verbPath = `ReactElements/getRowDataByObjectId/${session}/${assetType}/${tableName}`
    const url = `${window.server}/${verbPath}`
    axios.get(url).then(res => {
      if (res.data && isValidArray(res.data, 1)) {
        const assetClaimWithAssetTypes = {
          assetClaimId: assetClaims[i],
          subsector: res.data[0][`${tableName}.SUBSECTOR`],
          category: res.data[0][`${tableName}.CATEGORY`],
          type: res.data[0][`${tableName}.TYPE`]
        }
        assetClaimWithAssetTypesArr.push(assetClaimWithAssetTypes)
        store.dispatch({ type: 'GOT_AN_ASSET_CLAIM_WITH_ITS_TYPES', payload: assetClaimWithAssetTypesArr })
        if (assetTypes.length === assetClaimWithAssetTypesArr.length) {
          store.dispatch({ type: 'GOT_EVERY_ASSET_CLAIM_WITH_ITS_TYPES' })
          pairCalculationsWithAssetTypes(assetClaimWithAssetTypesArr, calculations)
        } else {
          store.dispatch({ type: 'GOT_THE_AVAILABLE_ASSET_CLAIMS_WITH_THEIR_TYPES' })
          pairCalculationsWithAssetTypes(assetClaimWithAssetTypesArr, calculations)
        }
      }
    }).catch(err => {
      console.error(err)
      store.dispatch({ type: 'FAILED_TO_GET_THE_ASSET_CLAIMS_WITH_TYPES' })
    })
  })
}

export function getCalculations(session, claimObjId, data, type, hashHistory, context, assetTypes) {
  store.dispatch({ type: `GETTING_THE_${type}_CALCULATIONS` })

  const dataToSend = new URLSearchParams()
  dataToSend.append('objectId', data)
  const wsName = strcmp(type, 'DAL') ? 'getDLCalculations' : 'getCalculations'
  let url = `${window.server}/WsPdna/${wsName}/${session}/${claimObjId}`
  let reqConfig = {}
  if (strcmp(type, 'DAL')) {
    reqConfig = { method: 'get', url }
  } else {
    reqConfig = { method: 'post', data: dataToSend, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
  }
  axios(reqConfig).then(res => {
    if (res.data) {
      if (res.data.type && strcmp(res.data.type, 'error')) {
        if (strcmp(res.data.title, 'Invalid session')) {
          logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
        } else {
          handleErrorResponse(res.data, context)
          store.dispatch({ type: `NO_${type}_CALCULATIONS_FOUND` })
        }
      } else {
        if (res.data.data && isValidArray(res.data.data, 1)) {
          if (res.data.data.length === 1) {
            store.dispatch({ type: `NO_${type}_CALCULATIONS_FOUND` })
          } else {
            store.dispatch({ type: `GOT_THE_${type}_CALCULATIONS`, payload: res.data.data })
            if (assetTypes) {
              getAssetTypePerAssetClaim(assetTypes, data, session, res.data.data)
            }
          }
        } else {
          store.dispatch({ type: `NO_${type}_CALCULATIONS_FOUND` })
        }
      }
    }
  }).catch(err => {
    store.dispatch({ type: `FAILED_TO_GET_THE_${type}_CALCULATIONS` })
    const { response } = err
    handleErrorResponse(response, context)
  })
}

export function translateClaimTarget(url) {
  return axios.get(url)
}

export function getClaimTargetLabel(target, tableName, context) {
  let claimTargetLabel
  switch (target) {
    case '1':
      claimTargetLabel = getTableLabel(tableName, 'target.entity', context)
      break
    case '2':
      claimTargetLabel = getTableLabel(tableName, 'target.state', context)
      break
    case '3':
      claimTargetLabel = getTableLabel(tableName, 'target.region', context)
      break
    case '4':
      claimTargetLabel = getTableLabel(tableName, 'target.municipality', context)
      break
    case '5':
      claimTargetLabel = getTableLabel(tableName, 'target.community', context)
      break
    case '6':
      claimTargetLabel = getTableLabel(tableName, 'target.village', context)
      break
    default:
      claimTargetLabel = ''
      break
  }
  return claimTargetLabel
}