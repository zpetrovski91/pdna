import { React, PropTypes, Loading, GridManager, axios, connect, elements, GenericForm, redux, ComponentManager } from 'perun-core'
const { useReducer, useState, useEffect } = React
const { store } = redux
const { alertUser } = elements
import { handleErrorResponse } from '../../../helpers/handleErrorResponse'
import { strcmp } from '../../../helpers/utils'
import { getMainLabel } from '../../../helpers/labels'
import OrgUnitsLocationWrapper from '../../../containers/FormWrappers/OrgUnitsLocationWrapper'

const AssignOrgUnit = ({ session, gridId, clickedUserRow, lastCodeValue }, context) => {
  const initialState = { loading: false, selectedLocation: undefined }
  const reducer = (currState, update) => ({ ...currState, ...update })
  const [state, setState] = useReducer(reducer, initialState)
  const { loading } = state
  const [form, setForm] = useState(undefined)

  useEffect(() => {
    generateForm();
    return () => {
      store.dispatch({ type: 'RESET_THE_LAST_CODE_VALUE' });
    };
  }, []);

  const checkOrgUnit = (actionType) => {
    const chooseAtLeastARegionLabel = getMainLabel('choose_at_least_a_region', context)
    if (!lastCodeValue) {
      alertUser(true, 'info', chooseAtLeastARegionLabel)
    } else {
      alertUser(true, 'warning', getMainLabel(`${actionType}_org_unit_prompt`, context), null,
        () => assignOrUnassignOrgUnit(actionType, lastCodeValue),
        () => { },
        true, getMainLabel('yes', context), getMainLabel('no', context)
      )
    }
  }

  const generateForm = () => {
    const formMethod = `/WsPdna/getCustomLocationJsonSchema/${session}/orgUnit`
    const id = 'ORG_FORM'
    const formLocation =
      <GenericForm
        params='FORM_DATA'
        key={id}
        id={id}
        method={formMethod}
        hideBtns={true}
        inputWrapper={OrgUnitsLocationWrapper}
      />
    setForm(formLocation)
  }
  const assignOrUnassignOrgUnit = (actionType) => {
    setState({ loading: true })
    const data = { objectArray: [clickedUserRow] }
    let url = `${window.server}/WsPdna/attachUserToOrgUnit/${session}/${lastCodeValue}`
    if (strcmp(actionType, 'unassign')) {
      url = `${window.server}/WsPdna/detachUserToOrgUnit/${session}/${lastCodeValue}`
    }
    const reqConfig = { method: 'post', url, data: JSON.stringify(data), headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      setState({ loading: false })
      if (res.data) {

        const resType = res.data.type?.toLowerCase() || 'info'
        alertUser(true, resType, res.data.title || '', res.data.message || '')
        if (strcmp(resType, 'success')) {
          GridManager.reloadGridData(gridId)
          ComponentManager.setStateForComponent('ORG_FORM', null, { saveExecuted: false })
        }
      }
    }).catch(err => {
      setState({ loading: false })
      store.dispatch({ type: 'RESET_THE_LAST_CODE_VALUE' });
      const { response } = err
      handleErrorResponse(response, context)
    })
  }

  return (
    <div className='org-unit-link-container'>
      {loading && <Loading />}
      {form}
      <div className='org-unit-link-btn-container'>
        <button
          id='assign-org-unit'
          className='org-unit-link-btn no-border-radius no-border'
          onClick={() => checkOrgUnit('assign')}
        >{getMainLabel('assign_org_unit', context)}
        </button>
      </div>
    </div>
  )
}

AssignOrgUnit.contextTypes = {
  intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  lastCodeValue: state.lastCodeValue.lastCodeValue
})

export default connect(mapStateToProps)(AssignOrgUnit)
