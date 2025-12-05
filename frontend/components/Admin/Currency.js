import { React, PropTypes, ComponentManager, GridManager, ExportableGrid, GenericForm, axios, connect, redux, elements } from 'perun-core'
const { useEffect, useReducer } = React
import useMount from '../../helpers/hooks/useMount'
const { store } = redux
const { alertUser } = elements
import { selectedRowStyle } from '../../config/config'
import CONSTANTS from '../../helpers/constants/constants'
const { CURRENCY } = CONSTANTS
import getCurrency from '../../helpers/getCurrency'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { strcmp, jsonToURI, resetFormSaveState } from '../../helpers/utils'

const Currency = ({ session, hashHistory }, context) => {
  const initialState = { grid: undefined, gridId: `${CURRENCY}_GRID`, form: undefined, formId: `${CURRENCY}_FORM` }
  const reducer = (currState, update) => ({ ...currState, ...update })
  const [state, setState] = useReducer(reducer, initialState)

  const { grid, gridId, form, formId } = state

  useMount(() => {
    generateGrid()
    generateForm()
  })

  useEffect(() => {
    return () => ComponentManager.cleanComponentReducerState(formId)
  }, [formId])

  const generateGrid = () => {
    const id = `${CURRENCY}_GRID`
    const gridConfig = `/WsPdna/getTableFieldList/${session}/${CURRENCY}/${id}`
    const gridData = `/WsPdna/getTableData/${session}/${CURRENCY}/0`
    const grid = <ExportableGrid gridType='READ_URL' key={id} id={id} configTableName={gridConfig} dataTableName={gridData}
      minHeight={380} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
    />

    setState({ grid })
  }

  const resetCurrencySaveState = () => resetFormSaveState(CURRENCY)

  const onSubmit = async (url, session) => {
    const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
    const data = jsonToURI(formData)
    const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    try {
      const res = await axios(reqConfig)
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
          } else {
            handleErrorResponse(res, context)
            resetCurrencySaveState()
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => {
            GridManager.reloadGridData(gridId)
            ComponentManager.setStateForComponent(gridId, null, { rowClicked: undefined, selectedIndexes: [] })
            store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
            generateForm(true)
          })
          resetCurrencySaveState()
          getCurrency(session)
        }
      }
    } catch (err) {
      const { response } = err
      handleErrorResponse(response, context)
      resetCurrencySaveState()
    }
  }

  const generateForm = reset => {
    const urlDataForm = `/ReactElements/getTableFormData/${session}/0/${CURRENCY}`
    const uiSchema = `/ReactElements/getTableUISchema/${session}/${CURRENCY}`
    const formMethod = `/ReactElements/getTableJSONSchema/${session}/${CURRENCY}`
    const urlSaveForm = `${window.server}/WsPdna/changeCurrency/${session}`
    const id = `${CURRENCY}_FORM`
    const form = <GenericForm params='READ_URL' key={id} id={id} method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm}
      addSaveFunction={() => onSubmit(urlSaveForm, session)} hideBtns={true}
    />
    if (reset) {
      ComponentManager.setStateForComponent(formId, 'formTableData', {})
    }

    setState({ form })
  }

  return <div className='data-container-secondary p-3'>
    {grid}
    <div className='mt-5 mb-3 d-flex flex-row justify-content-center align-items-center currency-form-container'>{form}</div>
  </div>
}

Currency.contextTypes = {
  intl: PropTypes.object.isRequired
}

Currency.propTypes = {
  session: PropTypes.string,
  hashHistory: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession
})

export default connect(mapStateToProps)(Currency)
