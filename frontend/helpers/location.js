import { axios, redux } from 'perun-core'
const { store } = redux
import { isValidArray } from './utils'
import { ddVerbPath } from '../config/config'
import CONSTANTS from './constants/constants'
const { SVAROG_CODES, PARENT_CODE_VALUE, LOCATION, LOCATION_ADDITIONAL_DATA_KEY } = CONSTANTS

export async function getRootLocation(session, fieldName) {
  const verbPath = `ReactElements/getTableWithFilter/${session}/${SVAROG_CODES}/${PARENT_CODE_VALUE}/${fieldName}/1`
  const url = `${window.server}/${verbPath}`
  try {
    const res = await axios.get(url)
    if (res?.data && isValidArray(res.data, 1)) {
      const rootLocation = res.data[0]
      const rootLocationObj = { value: rootLocation[`${SVAROG_CODES}.CODE_VALUE`], objectId: rootLocation[`${SVAROG_CODES}.OBJECT_ID`], labelCode: rootLocation[`${SVAROG_CODES}.LABEL_CODE`] }
      store.dispatch({ type: 'GOT_THE_ROOT_LOCATION', payload: rootLocationObj })
    }
  } catch (err) {
    console.error(err)
    store.dispatch({ type: 'FAILED_TO_GET_THE_ROOT_LOCATION' })
  }
}

export function getLocationDependencyDropdownProps(selectedInitialValue, ddVerbPathCustom) {
  return {
    tableName: LOCATION,
    ddVerbPath: ddVerbPathCustom || ddVerbPath,
    getAdditionalData: true,
    additionalDataKey: LOCATION_ADDITIONAL_DATA_KEY,
    triggerAutoDependentDropdownOnChange: true,
    disableInitialDependentDropdown: true,
    selectedInitialValue
  }
}
