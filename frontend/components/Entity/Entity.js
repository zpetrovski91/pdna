import {
  React, PropTypes, ComponentManager, GridManager, ExportableGrid, GenericForm, Loading, Modal,
  elements, createHashHistory, axios, redux, connect
} from 'perun-core'
const hashHistory = createHashHistory()
const { store, lastSelectedItem } = redux
const { alertUser } = elements
import { ModalLocationWrapper } from '../../containers/FormWrappers'
import { ddVerbPath, selectedRowStyle } from '../../config/config'
import { getSearchCriteriaByTableName } from '../../config/searchCriteriaConfig'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { strcmp, handleRowSelection, simpleJsonToURI, filterFalsy, flattenObject, selectObject } from '../../helpers/utils'
import icons from '../../svg/icons'


class Entity extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      grid: undefined,
      form: undefined,
      claimsPerEntityGridModal: undefined,
      gridId: '',
      formId: '',
      tableName: 'ENTITY',
      secondaryTableName: 'DISASTER_CLAIM',
      linkName: 'ENTITY_DISASTER_CLAIM',
      name: '',
      identity_code: '',
      phone: '',
      mobile: '',
      entityTypes: ['physical', 'legal'],
      entityTypesValues: ['1', '2'],
      selectedEntityType: 'physical',
      selectedEntityTypeValue: '1',
      controlRemoveBtn: true,
      objId: ''
    }
  }

  componentDidMount() {
    const { session, location } = this.props
    const { selectedEntityType, tableName } = this.state
    this.setRemove();
    store.dispatch(lastSelectedItem('resetState'))
    getObjectTypeId(session, tableName)
    if (location.search) {
      const entityObjId = new URLSearchParams(location.search).get('id')
      const entityType = new URLSearchParams(location.search).get('type')
      const selectedEntityTypeParam = strcmp(entityType, '1') ? 'physical' : 'legal'
      this.setState({ selectedEntityType: selectedEntityTypeParam, selectedEntityTypeValue: entityType })
      this.displaySelectedEntityForm(entityObjId, selectedEntityTypeParam)
    } else {
      this.displayEntityForm(selectedEntityType, false)
    }
    transformTheIdScreen('entity_management', this.context)
  }

  setRemove = (value) => {
    const { location } = this.props
    const { selectedEntityType, selectedEntityTypeValue } = this.state
    this.setState({ controlRemoveBtn: value })
    if (location.search) {
      const entityType = new URLSearchParams(location.search).get('type')
      const selectedEntityTypeParam = strcmp(entityType, '1') ? 'physical' : 'legal'
      this.showEntityInitialGrid(selectedEntityTypeParam, entityType)
    } else {
      this.showEntityInitialGrid(selectedEntityType, selectedEntityTypeValue)
    }
  }

  componentWillUnmount() {
    const { tableName, secondaryTableName } = this.state
    ComponentManager.cleanComponentReducerState(`${tableName}_SEARCH_GRID`)
    const claimsPerEntityGridId = `${tableName}_${secondaryTableName}_GRID`
    ComponentManager.cleanComponentReducerState(claimsPerEntityGridId)
    ComponentManager.setStateForComponent(claimsPerEntityGridId, null, { rowClicked: undefined, selectedIndexes: [] })
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], claimsPerEntityGridId] })
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME' })
  }

  generateSearchForm = () => {
    const criteria = getSearchCriteriaByTableName(this.state.tableName)

    return <div id='search-form' className={`form-secondary-sm p-2 mt-2`}>
      <div id='search-values' className='d-flex flex-row justify-content-start search-values-container'>
        {criteria.map((criterion, index) => (
          <div key={index} id={`${criterion.value.toLowerCase()}-search-input`} className={index === criteria.length - 1 ? 'mr-0' : 'mr-2'}>
            <label htmlFor={criterion.value.toLowerCase()} className={`control-label input-label-sm`}>
              {getTableLabel('entity', criterion.label, this.context)}
            </label>
            <input key={index} type='text' name={criterion.value.toLowerCase()} id={criterion.value.toLowerCase()}
              className='form-control no-border-radius' style={{ borderTopLeftRadius: index === 0 && '5px', borderBottomLeftRadius: index === 0 && '5px' }}
              onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey} value={this.state[criterion.value.toLowerCase()]}
            />
          </div>
        ))}
        <div id='search-button-container'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
        </div>
      </div>
    </div>
  }

  generateEntityTypesContainer = () => {
    const { entityTypes, entityTypesValues, selectedEntityType, tableName } = this.state
    return <ul className='nav nav-pills'>
      {entityTypes.map((entity, index) => (
        <li key={index} id={entity} className='nav-item'>
          <button className={`nav-link h5 svgHolder ${strcmp(selectedEntityType, entity) ? 'active' : ''}`} style={{ marginBottom: '0' }}
            onClick={() => this.handleEntityTypeSelection(entity, entityTypesValues[index])}
          >{icons[entity + 'Icon']}{getTableLabel(tableName.toLowerCase(), entity, this.context)}
          </button>
        </li>
      ))}
    </ul>
  }

  handleEntityTypeSelection = (type, value) => {
    const { location, history } = this.props
    this.setState({ selectedEntityType: type, selectedEntityTypeValue: value })
    this.showEntityInitialGrid(type, value)
    this.displayEntityForm(type)
    if (location.search) {
      new URLSearchParams(location.search).delete('id')
      new URLSearchParams(location.search).delete('type')
      history.replace(location.pathname)
    }
  }

  displayClaimsPerEntityGridModal = () => {
    const { session } = this.props
    const { secondaryTableName, linkName, objId } = this.state
    if (!objId) {
      alertUser(true, 'info', getMainLabel('select_only_one_entity_from_the_table', this.context))
    } else {
      const gridId = `${linkName}_GRID`
      const gridConfig = `/ReactElements/getTableFieldList/${session}/${secondaryTableName}`
      const gridData = `/ReactElements/getObjectByLink/${session}/${objId}/${secondaryTableName}/${linkName}/100`
      const grid = <ExportableGrid gridType='READ_URL' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={gridData}
        onRowClickFunct={this.onClaimPerEntityRowClick} minHeight={400} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
      />

      this.setState({
        claimsPerEntityGridModal: <Modal modalTitle={getMainLabel('claims_per_entity', this.context)} modalSize={80}
          closeModal={() => this.closeClaimsPerEntityGridModal(gridId)} modalContent={grid}
        />
      })
    }
  }

  closeClaimsPerEntityGridModal = gridId => {
    this.setState({ claimsPerEntityGridModal: undefined })
    ComponentManager.cleanComponentReducerState(gridId)
  }

  onClaimPerEntityRowClick = (id, idx, row) => {
    const { secondaryTableName } = this.state
    selectObject(id, row)
    setTimeout(selectObject(id, row), 500)
    const claimObjectId = row[`${secondaryTableName}.OBJECT_ID`]
    const claimId = row[`${secondaryTableName}.DISASTER_CLAIM_ID`]
    const claimStatus = row[`${secondaryTableName}.STATUS`].toLowerCase()
    const claimTarget = row[`${secondaryTableName}.TARGET`]
    const data = `${claimObjectId}/${claimId}/${claimStatus}/${claimTarget}`
    hashHistory.push(`/main/dala/claim/${data}`)
  }

  showEntityInitialGrid(selectedEntityType, selectedEntityTypeValue) {
    const { session } = this.props
    const { tableName } = this.state
    const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/${tableName}/${selectedEntityType}`
    const gridData = `/WsPdna/getDataFilteredByOrgUnits/${session}/${tableName}/${selectedEntityTypeValue}`
    const gridId = `INITIAL_${selectedEntityType.toUpperCase()}_${tableName}_GRID`
    const grid = <ExportableGrid
      className='entities-grid'
      gridType='READ_URL'
      key={gridId}
      id={gridId}
      configTableName={gridConfig}
      dataTableName={gridData}
      minHeight={220}
      toggleCustomButton
      customButton={this.state.controlRemoveBtn ? this.removeEntitiesPrompt : this.displayClaimsPerEntityGridModal}
      customButtonLabel={this.state.controlRemoveBtn ? getMainLabel('remove_entity', this.context) : getMainLabel('claims', this.context)}
      customButtonClassName='w-auto'
      additionalButton={this.state.controlRemoveBtn ? this.displayClaimsPerEntityGridModal : undefined}
      additionalButtonLabel={this.state.controlRemoveBtn ? getMainLabel('claims', this.context) : undefined}
      additionalButtonClassName='w-auto'
      onRowClickFunct={this.onEntityRowClick}
      onSelectChangeFunct={this.handleRowSelection}
      floatDownloadBtnsToRight
      customSelectedRowStyle={selectedRowStyle}
      customToolbarDescription={getMainLabel('saved_entities', this.context)}
    />

    ComponentManager.cleanComponentReducerState(gridId)
    this.setState({ grid: undefined, gridId }, () => this.setState({ grid }))
  }

  handleRowSelection = (selectedRows, gridId) => handleRowSelection(selectedRows, gridId)

  displayEntityForm = (selectedEntityType, deleteParams) => {
    const { session, location, history } = this.props
    const { tableName } = this.state
    const urlDataForm = `/ReactElements/getTableFormData/${session}/0/${tableName}`
    const urlSaveForm = `${window.server}/WsPdna/registerEntity/${session}/0/${selectedEntityType}`
    const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/${selectedEntityType}`
    const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/${selectedEntityType}`
    const formId = `INITIAL_${selectedEntityType.toUpperCase()}_${tableName}_FORM`
    const form = <GenericForm params='READ_URL' tableName={tableName} key={formId} id={formId}
      method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm} ddVerbPath={ddVerbPath}
      addSaveFunction={(e) => this.saveEntityForm(e, urlSaveForm, formId, session)} inputWrapper={ModalLocationWrapper} hideBtns='closeAndDelete'
    />

    if (deleteParams && location.search) {
      new URLSearchParams(location.search).delete('id')
      new URLSearchParams(location.search).delete('type')
      history.replace(location.pathname)
    }
    ComponentManager.cleanComponentReducerState(formId)
    this.setState({ form: undefined, formId }, () => this.setState({ form }))
  }

  saveEntityForm = async (e, url, formId, session) => {
    const { location } = this.props
    const { gridId, selectedEntityType } = this.state
    if (e && url) {
      const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
      const data = simpleJsonToURI(filterFalsy(flattenObject(formData)))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      try {
        const res = await axios(reqConfig)
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              alertUser(true, res.data.type.toLowerCase(), res.data.title, res.data.message, () => this.resetEntitySaveState())
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => this.reloadGrid())
            this.resetEntitySaveState()
            if (!location.search) {
              this.displayEntityForm(selectedEntityType)
            }
            ComponentManager.setStateForComponent(gridId, null, { rowClicked: undefined, selectedIndexes: [] })
            store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
            store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
          }
        }
      } catch (err) {
        const { response } = err
        const type = response.data.type || 'ERROR'
        const title = response.data.title || err
        const message = response.data.message || err
        alertUser(true, type.toLowerCase(), title, message, () => this.resetEntitySaveState())
      }
    }
  }

  resetEntitySaveState = () => ComponentManager.setStateForComponent(this.state.formId, null, { saveExecuted: false })

  onChange = e => this.setState({ [e.target.name]: e.target.value })

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      this.handleSearch()
    }
  }

  handleSearch = async () => {
    const { session } = this.props
    const { name, identity_code, phone, mobile } = this.state

    if (!name && !identity_code && !phone && !mobile) {
      return
    } else {
      const { tableName, selectedEntityType, selectedEntityTypeValue } = this.state
      const data = new URLSearchParams()
      data.append('ENTITY_TYPE', selectedEntityTypeValue)
      if (name) {
        data.append('ENTITY_NAME', name)
      }
      if (identity_code) {
        data.append('IDENTITY_CODE', identity_code)
      }
      if (phone) {
        data.append('PHONE', phone)
      }
      if (mobile) {
        data.append('MOBILE', mobile)
      }
      data.append('TABLE_NAME', 'ENTITY')

      const url = `${window.server}/WsPdna/getDisasterClaimsWithMultipleFiltersOrgUnit/${session}`
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      try {
        const res = await axios(reqConfig)
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              handleErrorResponse(res.data, this.context)
              this.showEntityInitialGrid(selectedEntityType, selectedEntityTypeValue)
            }
          } else {
            const gridId = `${tableName}_SEARCH_GRID`
            ComponentManager.cleanComponentReducerState(gridId)
            const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/${tableName}/${selectedEntityType}`
            const grid = <ExportableGrid
              className='entities-grid'
              gridType='SEARCH_GRID_DATA'
              key={gridId}
              id={gridId}
              configTableName={gridConfig}
              dataTableName={res.data}
              toggleCustomButton
              customButton={this.state.controlRemoveBtn ? this.removeEntitiesPrompt : this.displayClaimsPerEntityGridModal}
              customButtonLabel={this.state.controlRemoveBtn ? getMainLabel('remove_entity', this.context) : getMainLabel('claims', this.context)}
              customButtonClassName='w-auto'
              additionalButton={this.state.controlRemoveBtn ? this.displayClaimsPerEntityGridModal : undefined}
              additionalButtonLabel={this.state.controlRemoveBtn ? getMainLabel('claims', this.context) : undefined}
              additionalButtonClassName='w-auto'
              onRowClickFunct={this.onEntityRowClick}
              enableMultiSelect
              onSelectChangeFunct={this.handleRowSelection}
              minHeight={220}
              floatDownloadBtnsToRight
              customSelectedRowStyle={selectedRowStyle}
              customToolbarDescription={getMainLabel('saved_entities', this.context)}
            />
            this.setState({ grid: undefined }, () => this.setState({ grid }))
          }
        }
      } catch (err) {
        const { response } = err
        handleErrorResponse(response, this.context)
        this.showEntityInitialGrid(selectedEntityType, selectedEntityTypeValue)
      }
    }
  }

  removeEntitiesPrompt = () => {
    const { session } = this.props
    const { objId } = this.state
    if (!objId) {
      alertUser(true, 'info', getMainLabel('select_one_grid_row', this.context))
    }
    else {
      alertUser(true, 'warning', getMainLabel('remove_entities_prompt', this.context) + '?', null,
        () => this.removeEntities(objId, session), () => { }, true,
        getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }

  }

  removeEntities = async (selectedObjIds, session) => {
    this.setState({ loading: true })
    const url = `${window.server}/WsPdna/invalidateEntities/${session}`
    let data = new URLSearchParams()
    data.append('objectId', selectedObjIds)
    const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    try {
      const res = await axios(reqConfig)
      if (res.data) {
        this.setState({ loading: false })
        if (strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data, this.context)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.message)
          if (strcmp(res.data.type, 'success')) {
            this.reloadGrid()
          }
        }
      }
    } catch (err) {
      this.setState({ loading: false })
      const { response } = err
      handleErrorResponse(response, this.context)
    }
  }

  reloadGrid = () => {
    const { gridId } = this.state
    GridManager.reloadGridData(gridId)
    ComponentManager.setStateForComponent(gridId, 'selectedIndexes', [])
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
  }

  displaySelectedEntityForm = (objectId, entityType, deleteParams) => {
    const { session, location, history } = this.props
    const { tableName, selectedEntityType } = this.state
    const urlDataForm = `/ReactElements/getTableFormData/${session}/${objectId}/${tableName}`
    const urlSaveForm = `${window.server}/WsPdna/registerEntity/${session}/${objectId}/${entityType}`
    const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/${entityType}`
    const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/${entityType}`
    const formId = `INITIAL_${entityType.toUpperCase()}_${tableName}_FORM`
    const form = <GenericForm params='READ_URL' tableName={tableName} key={formId} id={formId}
      method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm} ddVerbPath={ddVerbPath}
      addSaveFunction={(e) => this.saveEntityForm(e, urlSaveForm, formId)} addCloseFunction={() => this.displayEntityForm(selectedEntityType, true)}
      inputWrapper={ModalLocationWrapper} hideBtns='delete'
    />

    if (deleteParams && location.search) {
      new URLSearchParams(location.search).delete('id')
      new URLSearchParams(location.search).delete('type')
      history.replace(location.pathname)
    }
    ComponentManager.cleanComponentReducerState(formId)
    this.setState({ form: undefined, formId }, () => this.setState({ form }))
  }

  onEntityRowClick = (id, idx, row) => {

    const { tableName } = this.state
    const entityTypeValue = row[`${tableName}.ENTITY_TYPE`]
    const entityType = strcmp(entityTypeValue, '1') ? 'physical' : 'legal'
    this.displaySelectedEntityForm(row[`${tableName}.OBJECT_ID`], entityType, true)
    this.setState({ objId: row[`${tableName}.OBJECT_ID`] })
  }

  render() {
    const { loading, grid, form, claimsPerEntityGridModal, selectedEntityType } = this.state

    return <div id='container' style={{ height: '90%', overflow: 'auto' }}>
      <div id='top-container' className='mt-3 mx-5'>
        <div className='row'>
          <div className='col-md-12 d-flex flex-row justify-content-center'>{this.generateEntityTypesContainer()}</div>
        </div>
        <div className={`searchGridHolder-sm`}>
          <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2'>{this.generateSearchForm()}</div>
          <div className='col-md-12 mt-n2 mb-2'>{grid}</div>
        </div>
      </div>
      <div id='bottom-container' className='entity-form-and-grid-container entity mt-1 mx-5'>
        <div className='row'>
          <div className='col-md-12 mt-3'>
            <div className='icons'>
              <div className='resetBtn'>
                <button
                  id='search'
                  className='reset no-border-radius no-border'
                  onClick={() => this.displayEntityForm(selectedEntityType, true)}
                >
                  <i className="fas fa-redo-alt" style={{ color: '#ffffff' }}></i>
                </button>
              </div>
            </div>
            {form}
          </div>
        </div>
      </div>
      {claimsPerEntityGridModal}
      {loading && <Loading />}
    </div>
  }
}

Entity.contextTypes = {
  intl: PropTypes.object.isRequired
}

Entity.propTypes = {
  location: PropTypes.object,
  history: PropTypes.object,
  session: PropTypes.string,
  selectedGridRows: PropTypes.array
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  selectedGridRows: state.selectedGridRows.selectedGridRows
})

export default connect(mapStateToProps)(Entity)