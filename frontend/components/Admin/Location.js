import {
  React, PropTypes, ComponentManager, GridManager, ExportableGrid, GenericForm, DependencyDropdown,
  axios, createHashHistory, elements, redux, connect
} from 'perun-core'
const { useEffect, useReducer, useRef } = React
import useMount from '../../helpers/hooks/useMount'
const hashHistory = createHashHistory()
const { alertUser } = elements
const { store } = redux
import { core } from '../Map'
const { Map: MapInstance } = core
import Map from '../Map/Map'
import { center, zoomLevel } from '../Map/config'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { selectedRowStyle } from '../../config/config'
import CONSTANTS from '../../helpers/constants/constants'
const { LOCATION } = CONSTANTS
import { strcmp, flattenObject, jsonToURI, getDynamicKey } from '../../helpers/utils'
import icons from '../../svg/icons'
import AdminConsoleLocationWrapper from '../../containers/FormWrappers/AdminConsoleLocationWrapper'
import { LocationFormWrapper } from '../../containers/FormWrappers'

const Location = ({ session, rootLocation, lastCodeValue }, context) => {
  const initialState = { grid: undefined, gridId: '', form: undefined, formId: '', tableName: LOCATION }
  const reducer = (currState, update) => ({ ...currState, ...update })
  const [state, setState] = useReducer(reducer, initialState)
  const { grid, gridId, form, formId, tableName } = state
  const gridIdRef = useRef(gridId)
  const formIdRef = useRef(formId)

  useMount(() => {
    generateGrid(session, { type: 'initial' })
    generateForm(session)
    store.dispatch({ type: 'WE_ARE_IN_THE_CONSOLE_LOCATION_MANAGEMENT' })
  })

  useEffect(() => {
    gridIdRef.current = gridId
    return () => {
      store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], ''] })
      ComponentManager.cleanComponentReducerState(gridId)
      store.dispatch({ type: 'RESET_THE_COORDINATES' })
      store.dispatch({ type: 'RESET_THE_LAST_CODE_VALUE' });
    }
  }, [gridId])

  useEffect(() => {
    formIdRef.current = formId
  }, [formId])


  const onSubmit = async (e, url, formId, session) => {
    if (e && url && formId) {
      const formData = ComponentManager.getStateForComponent(formIdRef.current, 'formTableData')
      const data = jsonToURI(flattenObject(formData))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      try {
        const res = await axios(reqConfig)
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
            } else {
              alertUser(true, res.data.type.toLowerCase(), res.data.title, res.data.message, () => resetLocationFormSaveState())
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => {
              GridManager.reloadGridData(gridIdRef.current)
              resetLocationFormSaveState()
              // Reset everything after successfully registering or editing a location
              // Revise this!
              generateForm(session, null, true)
            })
          }
        }
      } catch (err) {
        const { response } = err
        handleErrorResponse(response, context)
        resetLocationFormSaveState()
      }
    }
  }

  const resetLocationFormSaveState = () => ComponentManager.setStateForComponent(formIdRef.current, null, { saveExecuted: false })

  const generateForm = async (session, objectId, clearData) => {
    let randomId = getDynamicKey()
    const locationObjId = objectId || 0
    const urlSaveForm = `${window.server}/WsPdna/registerLocation/${session}/${locationObjId}`
    const formMethod = `/WsPdna/getCustomLocationJsonSchema/${session}/location`
    const uiSchema = `/WsPdna/getCustomUiSchema/${session}/location`
    const formId = `${tableName}_${randomId}_FORM`
    const hideBtns = objectId ? 'delete' : 'closeAndDelete'
    const closeFn = objectId ? () => generateForm(session, null, true) : () => { return false }

    if (clearData) {
      ComponentManager.setStateForComponent(gridIdRef.current, null, { rowClicked: undefined, selectedIndexes: [] })
      store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridIdRef.current] })
      // Reset the coordinates & reset the map view to the initial center & zoom level
      store.dispatch({ type: 'RESET_THE_COORDINATES' })
      MapInstance.setView(center, zoomLevel)
    }


    const data = new URLSearchParams();
    data.append('TABLE_NAME', 'LOCATION');
    data.append('OBJ_ID', locationObjId);
    const formDataWsPath = `WsPdna/getCustomFormData/${session}`
    const formDataUrl = `${window.server}/${formDataWsPath}`
    const reqConfig = { method: 'post', data: data, url: formDataUrl, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    try {
      const res = await axios(reqConfig)
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            handleErrorResponse(res.data, context)
          }
        } else {
          const form = <GenericForm params='FORM_DATA'
            key={formId}
            id={formId}
            tableName={tableName}
            inputWrapper={LocationFormWrapper}
            addCloseFunction={closeFn}
            addSaveFunction={(e) => onSubmit(e, urlSaveForm, formIdRef.current, session)}
            method={formMethod}
            tableFormDataMethod={res.data?.data}
            uiSchemaConfigMethod={uiSchema}
            hideBtns={hideBtns}
            noValidate

          />
          setState({ form, formId })
        }
      }
    } catch (err) {
      const { response } = err
      handleErrorResponse(response, context)
    }
  }

  const generateGrid = (session, data) => {
    let randomId = getDynamicKey()
    const { type, selectedLocationLevel } = data
    if (strcmp(type, 'data')) {
      // When searching, if a row was clicked from the previous grid (thus a form for that row has been generated), clear the form data
      const prevGridClickedRow = ComponentManager.getStateForComponent(gridIdRef.current, 'rowClicked')
      if (prevGridClickedRow) {
        generateForm(session, null, true)
      }
    }
    const gridType = strcmp(type, 'initial') ? 'SEARCH_GRID_DATA' : 'READ_URL'
    const gridId = `${tableName}_${randomId}_GRID`
    const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/${tableName}/0`
    const dataUrl = `/WsPdna/getDataFilteredByOrgUnits/${session}/FILTER_LOCATIONS/${lastCodeValue}`
    const gridData = strcmp(type, 'initial') ? [] : dataUrl
    const grid = <ExportableGrid gridType={gridType} key={gridId} id={gridId} configTableName={gridConfig} dataTableName={gridData}
      onRowClickFunct={(id, idx, row) => onRowClick(id, idx, row, session)} minHeight={200} floatDownloadBtnsToRight
      customSelectedRowStyle={selectedRowStyle}
    />

    setState({ grid, gridId })
  }

  const onRowClick = (id, idx, row, session) => {
    const objectId = row[`${tableName}.OBJECT_ID`]
    const lat = Number(row[`${tableName}.LATITUDE`])
    const lng = Number(row[`${tableName}.LONGITUDE`])

    generateForm(session, objectId)
    if (lat && lng) {
      const latLng = [lat, lng]
      store.dispatch({ type: 'GOT_THE_COORDINATES', payload: latLng })
    } else {
      store.dispatch({ type: 'RESET_THE_COORDINATES' })
    }
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[row], id] })
  }

  const handleSearch = () => {
    store.dispatch({ type: 'RESET_THE_LAST_CODE_VALUE' });
    if (!lastCodeValue) {
      return;
    } else {
      let selectedLocationLevel = ''
      let length;
      if (lastCodeValue) {
        length = lastCodeValue.length;
      }
      if (length === 4) {
        selectedLocationLevel = 'LEVEL_2'
      }
      else if (length === 6) {
        selectedLocationLevel = "LEVEL_3"
      } else if (length === 8) {
        selectedLocationLevel = 'LEVEL_4'
      }
      else if (length === 10) {
        selectedLocationLevel = 'LEVEL_5'
      }
      else if (length === 12) {
        selectedLocationLevel = 'LEVEL_6'
      }
      generateGrid(session, { type: 'data', selectedLocationLevel })
    }
  }


  const generateSearchDependencyDropdown = () => {
    const formMethod = `/WsPdna/getCustomLocationJsonSchema/${session}/orgUnit`
    const id = 'LOCATION_FORM'
    return (<GenericForm
      params='FORM_DATA'
      key={id}
      id={id}
      method={formMethod}
      hideBtns={true}
      inputWrapper={AdminConsoleLocationWrapper}
    />)

  }

  return <div className='data-container-secondary p-3'>
    <div className={`searchGridHolder-sm mt-n1`}>
      <div className={`d-flex flex-row justify-content-start form-sm locationInput`}>
        {generateSearchDependencyDropdown()}
        <div id='search-button-container' className='mt-n1'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={handleSearch}>{icons.search}</button>
        </div>
      </div>
    </div>
    {grid}
    <div className='console-location-container mt-4 locationInput'>
      <div className='console-location-container-child'>{form}</div>
      <div className='console-location-container-child'><Map renderedFromAdminConsole={true} /></div>
    </div>
  </div>
}

Location.contextTypes = {
  intl: PropTypes.object.isRequired
}

Location.propTypes = {
  session: PropTypes.string,
  rootLocation: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  rootLocation: state.rootLocation.location,
  lastCodeValue: state.lastCodeValue.lastCodeValue
})

export default connect(mapStateToProps)(Location)
