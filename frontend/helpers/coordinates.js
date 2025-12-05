import { axios, elements, redux } from 'perun-core'
const { alertUser } = elements
const { store } = redux
import { handleErrorResponse, logOutAfterInvalidSession } from './handleErrorResponse'
import { strcmp, isValidArray, jsonToURI } from './utils'

export async function getCoordinates(session, objectId, context, hashHistory, tableName) {
  const verbPath = `WsPdna/getCoordinates/${session}`
  const url = `${window.server}/${verbPath}`
  const dataObj = { TABLE_NAME: tableName, OBJECT_ID: objectId }
  const data = jsonToURI(dataObj)
  const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
  try {
    const res = await axios(reqConfig)
    if (res.data) {
      if (res.data.type && strcmp(res.data.type, 'error')) {
        if (strcmp(res.data.title, 'Invalid session')) {
          logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title, res.data.message || '')
        }
      } else {
        if (isValidArray(res.data.data, 1)) {
          let coordinates = []
          res.data.data.forEach(obj => {
            if (strcmp(typeof obj, 'object') && Object.keys(obj).length > 0) {
              Object.values(obj).forEach(coordinatesInfo => {
                if (strcmp(typeof coordinatesInfo, 'object') && Object.keys(coordinatesInfo).length > 0) {
                  if (coordinatesInfo.LATITUDE && coordinatesInfo.LONGITUDE) {
                    let dataArr = [Number(coordinatesInfo.LATITUDE), Number(coordinatesInfo.LONGITUDE)]
                    if (strcmp(tableName, 'DISASTER')) {
                      dataArr = [...dataArr, {
                        totalClaims: coordinatesInfo?.TOTAL_CLAIMS,
                        totalDamage: coordinatesInfo?.TOTAL_DAMAGE,
                        totalLoss: coordinatesInfo?.TOTAL_LOSS,
                        locationName: coordinatesInfo?.LOCATION
                      }]
                    }
                    coordinates.push(dataArr)
                    if (isValidArray(coordinates, 1)) {
                      // Get only the unique coordinate pairs
                      const uniqueCoordinatesSet = new Set(coordinates.map(JSON.stringify))
                      // Convert the unique set of coordinate pairs to an array & dispatch it to the store
                      const uniqueCoordinates = Array.from(uniqueCoordinatesSet).map(JSON.parse)
                      if (strcmp(tableName, 'DISASTER')) {
                        store.dispatch({ type: `GOT_THE_${tableName}_COORDINATES`, payload: { coordinates: uniqueCoordinates } })
                      } else {
                        store.dispatch({
                          type: `GOT_THE_${tableName}_COORDINATES`, payload: {
                            coordinates: uniqueCoordinates, numOfAssetClaims: res.data.data.length
                          }
                        })
                      }
                    }
                  } else {
                    store.dispatch({ type: `FAILED_TO_GET_THE_${tableName}_COORDINATES` })
                  }
                } else {
                  store.dispatch({ type: `FAILED_TO_GET_THE_${tableName}_COORDINATES` })
                }
              })
            } else {
              store.dispatch({ type: `FAILED_TO_GET_THE_${tableName}_COORDINATES` })
            }
          })
        }
      }
    }
  } catch (err) {
    const { response } = err
    store.dispatch({ type: `FAILED_TO_GET_THE_${tableName}_COORDINATES` })
    handleErrorResponse(response, context)
  }
}
