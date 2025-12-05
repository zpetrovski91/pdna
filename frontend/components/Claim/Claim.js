import {
  React, PropTypes, ComponentManager, GridManager, ExportableGrid, GenericForm, Loading,
  elements, createHashHistory, axios, redux, connect, Modal
} from 'perun-core'
const hashHistory = createHashHistory()
const { store, lastSelectedItem } = redux
const { alertUser } = elements
import { DisasterClaimFormWrapper } from '../../containers/FormWrappers'
import { ddVerbPath, selectedRowStyle } from '../../config/config'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import getCodeList from '../../helpers/getCodeList'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { strcmp, isValidArray, handleRowSelection, selectObject, jsonToURI, flattenObject } from '../../helpers/utils'
import icons from '../../svg/icons'
import SearchByDisaster from './SearchByDisaster'

class Claim extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      grid: undefined,
      form: undefined,
      showEntityDropdown: false,
      disasterSearchModal: undefined,
      selectedDisasterName: '',
      id: '',
      status: '',
      target: '',
      disasterType: '',
      specificDisaster: '',
      tableName: 'DISASTER_CLAIM',
      secondaryTableName: 'DISASTER',
      tertiaryTableName: 'ENTITY',
      claimTargets: ['location', 'entity'],
      claimTargetsValues: ['location', 'legal'],
      selectedTargetType: 'location',
      selectedTargetTypeValue: 'location',
      claimStatusSearchValues: ['FINAL', 'DRAFT'],
      claimStatusSearchNames: ['final', 'draft'],
      claimTargetSearchValues: ['1', '2', '3', '4', '5',],
      claimTargetSearchNames: ['entity', 'state', 'region', 'municipality', 'community'],
      disasterTypes: undefined,
      disasterObjIds: undefined,
      disasterModal: false
    }
  }

  componentDidMount() {
    const { session } = this.props
    const { tableName } = this.state
    store.dispatch(lastSelectedItem('resetState'))
    getObjectTypeId(session, tableName)
    this.showClaimInitialGrid()
    this.displayClaimForm(this.state.selectedTargetType)
    getCodeList(this.props.session, 'DISASTER_MAINCLASS')
    window.addEventListener('click', this.handleEntityDropdownOutsideClick)
    transformTheIdScreen('claim_management', this.context)
  }

  componentWillUnmount() {
    const { tableName } = this.state
    ComponentManager.cleanComponentReducerState(`${tableName}_GRID`)
    store.dispatch({ type: 'RESET_THE_CODE_LIST' })
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME' })
    store.dispatch({ type: 'RESET_THE_SELECTED_DISASTER_VALUES' })
    store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
    store.dispatch({ type: 'RESET_THE_DISASTER_LOCATION_OBJ_ID', payload: undefined })
    window.removeEventListener('click', this.handleEntityDropdownOutsideClick)
  }

  handleEntityDropdownOutsideClick = e => {
    const entityDropdownHolder = document.getElementById('entity-dropdown-holder')
    if (!entityDropdownHolder.contains(e.target)) {
      this.setState({ showEntityDropdown: false })
    }
  }

  generateSearchForm = () => {
    const { disasterTypeCodeList } = this.props
    const { id, status, target, disasterType, specificDisaster, disasterTypes, tableName, secondaryTableName } = this.state

    return <div id='search-form' className={'form-sm'}>
      <div id='search-values' className={'values-container-secondary-sm'}>
        <div id='disaster-type-search-input' className='mr-2'>
          <label htmlFor='disasterType' className={`control-label input-label-sm`}>
            {getTableLabel(secondaryTableName.toLowerCase(), 'type', this.context)}
          </label>
          <select id='disasterType' name='disasterType' className='form-control no-border-radius' onChange={this.onDisasterTypeChange}
            onKeyDown={this.handleSearchByTheEnterKey} value={disasterType}
          >
            <option selected value='0'>{getMainLabel('select_a_class', this.context)}</option>
            {disasterTypeCodeList && Object.keys(disasterTypeCodeList).map((key, index) => (
              <option key={key} value={key}>{Object.values(disasterTypeCodeList)[index]}</option>
            ))}
          </select>
        </div>
        {disasterTypes && <div id='specific-disaster-search-input' className='mr-2'>
          <label htmlFor='specificDisaster' className={`control-label input-label-sm`}>
            {getTableLabel(secondaryTableName.toLowerCase(), 'specific', this.context)}
          </label>
          <select id='specificDisaster' name='specificDisaster' className='form-control no-border-radius' onChange={this.onChange}
            onKeyDown={this.handleSearchByTheEnterKey} value={specificDisaster}
          >
            <option selected value='0'>{getMainLabel('select_a_type', this.context)}</option>
            {disasterTypes && Object.keys(disasterTypes).map((key, index) => (
              <option key={key} value={key}>{Object.values(disasterTypes)[index]}</option>
            ))}
          </select>
        </div>}
        <div id='id-search-input' className='mr-2'>
          <label htmlFor='id' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'id', this.context)}
          </label>
          <input type='text' name='id' id='id' className='form-control' style={{ borderTopRightRadius: '0', borderBottomRightRadius: '0' }}
            value={id} onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey}
          />
        </div>
        <div id='status-search-input' className='mr-2'>
          <label htmlFor='status' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'status', this.context)}
          </label>
          <select name='status' id='status' className='form-control no-border-radius' value={status} onChange={this.onChange}>
            <option selected value='0'>{getMainLabel('select_a_status', this.context)}</option>
            {this.generateStatusSearchValuesDropdown()}
          </select>
        </div>
        <div id='target-search-input' className='mr-2'>
          <label htmlFor='target' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'target', this.context)}
          </label>
          <select name='target' id='target' className='form-control no-border-radius' value={target} onChange={this.onChange}>
            <option selected value='0'>{getMainLabel('select_a_target', this.context)}</option>
            {this.generateTargetSearchValuesDropdown()}
          </select>
        </div>
        <div id='search-button-container'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
        </div>
        <button id='search' className={`button-secondary-sm no-border-radius no-border searchDisaster`} onClick={this.searchDisaster}>{getMainLabel('search_by_disaster', this.context)}</button>
      </div>
    </div>
  }
  searchDisaster = () => {
    this.setState({
      disasterModal: <Modal modalTitle='Search by disasters' modalSize={90} closeModal={() => this.closeSearchDisaster(true)} modalContent={<SearchByDisaster closeSearchDisaster={this.closeSearchDisaster}></SearchByDisaster>} forceCloseOnEsc />
    })
  }
  closeSearchDisaster = () => {
    this.setState({ disasterModal: undefined })
  }
  generateTargetTypesContainer = () => {
    const { selectedTargetType, tableName, tertiaryTableName, showEntityDropdown } = this.state
    const entitySelectorLabel = !strcmp(selectedTargetType, 'location') ? selectedTargetType : 'select_entity_type'
    return <ul className='nav nav-pills'>
      <li id='location' className='nav-item' style={{ display: 'flex', width: '35vh' }}>
        <button className={`nav-link h5 mb-0 svgHolder ${strcmp(selectedTargetType, 'location') ? 'active' : ''}`} onClick={() => this.displayClaimForm('location')}>
          {icons.location}{getTableLabel(tableName.toLowerCase(), `target.location`, this.context)}
        </button>
      </li>
      <li id='entity' className='nav-item' style={{ display: 'flex', width: '35vh' }}>
        <div id='entity-dropdown-holder' className='btn-group' style={{ width: '35vh' }}>
          <button id='entity-dropdown-toggle' className={`nav-link h5 mb-0 svgHolder dropdown-toggle ${!strcmp(selectedTargetType, 'location') ? 'active' : ''}`}
            onClick={() => this.toggleDropdown()}>{icons.legalEntityIcon}{getTableLabel(tertiaryTableName.toLowerCase(), entitySelectorLabel, this.context)}
          </button>
          {showEntityDropdown && <div id='entity-dropdown' className='dropdown-menu'>
            <span style={{ fontWeight: '600' }} className='pl-3'>{icons.legalSvg}{getMainLabel('legal_entity', this.context)}</span>
            <div className='dropdown-divider'></div>
            <button className={`dropdownItemStyle-sm dropdown-item ${strcmp(selectedTargetType, 'legal') ? 'active' : ''}`}
              onClick={() => this.displayClaimForm('legal')}>{getMainLabel('new_legal_entity', this.context)}</button>
            <button className={`dropdownItemStyle-sm dropdown-item ${strcmp(selectedTargetType, 'existing_legal') ? 'active' : ''}`}
              onClick={() => this.displayClaimForm('existing_legal')}>{getMainLabel('existing_legal_entity', this.context)}</button>
            <div className='dropdown-divider'></div>
            <span style={{ fontWeight: '600' }} className='pl-3'>{icons.userIcon}{getMainLabel('physical_entity', this.context)}</span>
            <div className='dropdown-divider'></div>
            <button className={`dropdownItemStyle-sm dropdown-item ${strcmp(selectedTargetType, 'physical') ? 'active' : ''}`}
              onClick={() => this.displayClaimForm('physical')}>{getMainLabel('new_physical_entity', this.context)}</button>
            <button className={`dropdownItemStyle-sm dropdown-item ${strcmp(selectedTargetType, 'existing_physical') ? 'active' : ''}`}
              onClick={() => this.displayClaimForm('existing_physical')}>{getMainLabel('existing_physical_entity', this.context)}</button>
          </div>}
        </div>
      </li>
    </ul>
  }

  toggleDropdown = () => this.setState({ showEntityDropdown: !this.state.showEntityDropdown })

  handleClaimTargetSelection = (type, value) => {
    this.setState({ selectedTargetType: type, selectedTargetTypeValue: value })
    this.displayClaimForm(value)
  }

  getDependentDropdown = selectedType => {
    const { session } = this.props
    const { secondaryTableName } = this.state
    const wsPath = `WsPdna/getDependentDropdown/${session}/${secondaryTableName}/${selectedType}`
    const url = `${window.server}/${wsPath}`
    axios.get(url).then(res => {
      if (res.data?.data && isValidArray(res.data?.data?.items, 1)) {
        const disasterTypes = {}
        res.data.data.items.forEach(disasterType => Reflect.set(disasterTypes, disasterType.CODE_VALUE, disasterType.LBL_TRANSL))
        this.setState({ disasterTypes })
      } else {
        this.setState({ disasterTypes: undefined })
      }
    }).catch(err => console.error(err))
  }

  generateStatusSearchValuesDropdown = () => {
    const { tableName, claimStatusSearchNames, claimStatusSearchValues } = this.state
    return claimStatusSearchValues.map((singleValue, index) => (
      <option key={singleValue} value={singleValue}>{getTableLabel(tableName.toLowerCase(), claimStatusSearchNames[index], this.context)}</option>
    ))
  }

  generateTargetSearchValuesDropdown = () => {
    const { tableName, claimTargetSearchNames, claimTargetSearchValues } = this.state
    return claimTargetSearchValues.map((singleValue, index) => (
      <option key={singleValue} value={singleValue}>{getTableLabel(tableName.toLowerCase(), 'target.' + claimTargetSearchNames[index], this.context)}</option>
    ))
  }

  removeCasePrompt = () => {
    const { selectedGridRows } = this.props;
    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', getMainLabel('select_only_one_grid_row', this.context));
    }
    else if (isValidArray(selectedGridRows, 2)) {
      alertUser(true, 'info', getMainLabel('select_only_one_grid_row', this.context));
    }
    else {
      alertUser(true, 'warning', getMainLabel('remove_disaster_case_prompt', this.context) + '?', null,
        () => this.removeCase(), () => { }, true,
        getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  };

  removeCase = () => {
    const { selectedGridRows, session } = this.props
    const disasterObjId = selectedGridRows[0]['DISASTER_CLAIM.OBJECT_ID']
    const wsPath = `WsPdna/invalidateDisasterCase/${session}/${disasterObjId}`
    const url = `${window.server}/${wsPath}`
    axios.get(url).then(res => {
      if (res.data) {
        alertUser(true, res.data.type.toLowerCase(), res.data.title, res.data.message)
        if (res.data.type === 'SUCCESS') {
          this.reloadGrid()
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  showClaimInitialGrid = () => {
    const { session, userGroups } = this.props
    const { tableName } = this.state
    const gridConfig = `/ReactElements/getTableFieldList/${session}/${tableName}`
    const gridData = `/WsPdna/getDataFilteredByOrgUnits/${session}/${tableName}/0`
    const gridId = `${tableName}_GRID`
    const isAdmin = userGroups?.includes('PDNA_ADMINISTRATORS');

    const buttonsArray = [
      {
        name: getMainLabel('change_disaster_claim_status', this.context),
        action: () => { this.changeDisasterClaimStatusPrompt() },
        id: 'change_disaster_claim',
      },
      ...(isAdmin ? [{
        name: getMainLabel('remove_disaster_case', this.context),
        action: () => { this.removeCasePrompt() },
        id: 'remove-disaster-claim',
      }] : []),
    ];

    const grid = <ExportableGrid
      className='disaster-claims-grid'
      gridType='READ_URL'
      key={gridId}
      id={gridId}
      configTableName={gridConfig}
      dataTableName={gridData}
      onRowClickFunct={this.onClaimRowClick}
      buttonsArray={buttonsArray}
      enableMultiSelect
      onSelectChangeFunct={this.handleRowSelection}
      minColumnWidth={140} minHeight={220} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
      customToolbarDescription={getMainLabel('saved_disaster_claims', this.context)}
    />

    ComponentManager.cleanComponentReducerState(gridId)
    this.setState({ grid: undefined }, () => this.setState({ grid }))
  }

  handleRowSelection = (selectedRows, gridId) => handleRowSelection(selectedRows, gridId)

  onDisasterRowClick = (id, idx, row) => {
    const { tableName } = this.state
    const objectId = row[`${tableName}.OBJECT_ID`]
    const name = row[`${tableName}.NAME`]
    this.setState({ searchValue: objectId, selectedDisasterName: name })
    this.closeDisasterSearchModal()
  }

  closeDisasterSearchModal = () => this.setState({ disasterSearchModal: undefined })

  displayClaimForm = type => {
    const { session } = this.props
    const { tableName } = this.state
    const urlDataForm = `/ReactElements/getTableFormData/${session}/0/${tableName}`
    const urlSaveForm = `${window.server}/WsPdna/registerDisasterClaim/${session}/0`
    let uiSchema = `/ReactElements/getTableUISchema/${session}/${tableName}`
    let formMethod = `/ReactElements/getTableJSONSchema/${session}/${tableName}`
    if (type) {
      uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/${type}`
      formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/${type}`
    }
    const formId = Math.floor(Math.random() * 999999).toString(36)
    const form = <GenericForm params='READ_URL' tableName={tableName} key={formId} id={formId}
      method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm} ddVerbPath={ddVerbPath}
      addSaveFunction={(e) => this.saveClaimForm(e, urlSaveForm, session, formId)} inputWrapper={DisasterClaimFormWrapper} hideBtns='closeAndDelete'
    />

    ComponentManager.cleanComponentReducerState(formId)
    store.dispatch({ type: 'SELECTED_TARGET_TYPE', payload: type })
    this.setState({ form: undefined }, () => this.setState({ form, showEntityDropdown: false, selectedTargetType: type }))
  }

  saveClaimForm = (e, url, session, formId) => {
    const { tableName, selectedTargetType } = this.state
    if (e && url) {
      const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
      if (!strcmp(selectedTargetType, 'location')) {
        formData['TARGET'] = '1'
        if (strcmp(selectedTargetType, 'legal')) {
          formData["ENTITY_TYPE"] = '2';
        } else {
          formData["ENTITY_TYPE"] = '1';
        }
      }
      const data = jsonToURI(flattenObject(formData))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              this.resetClaimSaveState(formId)
              handleErrorResponse(res.data, this.context)
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => {
              if (res.data.data && Object.keys(res.data.data).length > 1) {
                const objectId = res.data.data.OBJECT_ID
                const objectTypeId = res.data.data.OBJECT_TYPE
                const disasterClaimId = res.data.data.DISASTER_CLAIM_ID
                const status = res.data.data.STATUS.toLowerCase()
                const target = res.data.data.TARGET
                const locationObjectId = res.data.data.LOCATION_OBJ_ID
                store.dispatch({ type: 'GET_THE_CLAIM_LOCATION_OBJ_ID', payload: locationObjectId })
                store.dispatch({ type: 'GET_THE_CLAIM_OBJECT_TYPE_ID', payload: objectTypeId })
                hashHistory.push(`/main/dala/claim/${objectId}/${disasterClaimId}/${status}/${target}`)
              }
            }, () => GridManager.reloadGridData(`${tableName}_GRID`), true,
              getMainLabel('open_claim', this.context), getMainLabel('dismiss', this.context)
            )
            this.resetClaimSaveState(formId)
            ComponentManager.setStateForComponent(`${tableName}_GRID`, null, { rowClicked: undefined, selectedIndexes: [] })
            this.displayClaimForm(selectedTargetType)
            store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
            store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
          }
        }
      }).catch(err => {
        this.resetClaimSaveState(formId)
        const { response } = err
        handleErrorResponse(response, this.context)
      })
    }
  }

  resetClaimSaveState = (formId) => {
    ComponentManager.setStateForComponent(formId, null, { saveExecuted: false })
  }

  getDisasterObjIds = (disasterType, specificDisaster) => {
    const { session } = this.props
    const url = `${window.server}/WsPdna/getDisastersObjIds/${session}`
    const data = new URLSearchParams()
    data.append('DISASTER_MAINCLASS', disasterType)
    if (specificDisaster) {
      data.append('SPECIFIC_DISASTER', specificDisaster)
    }
    const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res?.data && isValidArray(res?.data, 1)) {
        this.setState({ disasterObjIds: res.data })
      } else {
        this.setState({ disasterObjIds: undefined })
      }
    }).catch(err => {
      console.error(err)
      this.setState({ disasterObjIds: undefined })
    })
  }

  onChange = e => {
    this.setState({ [e.target.name]: e.target.value })
    if (strcmp(e.target.name, 'specificDisaster')) {
      const value = strcmp(e.target.value, '0') ? '' : e.target.value
      this.getDisasterObjIds(this.state.disasterType, value)
    }
  }

  onDisasterTypeChange = e => {
    this.setState({ [e.target.name]: e.target.value, specificDisaster: '' })
    this.getDependentDropdown(e.target.value)
    this.getDisasterObjIds(e.target.value, '')
  }

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      this.handleSearch()
    }
  }

  handleSearch = () => {
    const { session, disasterObjId } = this.props
    const { id, status, target, disasterType, specificDisaster, disasterObjIds, tableName } = this.state
    const data = new URLSearchParams()
    if (disasterObjId) {
      data.append('DISASTER_OBJ_ID', disasterObjId)
    }
    if (!id && (!status || strcmp(status, '0')) && (!target || strcmp(target, '0')) && !isValidArray(disasterObjIds, 1) && !disasterObjId) {
      if (((disasterType && !strcmp(disasterType, '0')) || (specificDisaster && !strcmp(specificDisaster, '0')))) {
        alertUser(true, 'info', 'No disasters found for the specified Class/Type')
      } else {
        return
      }
    } else {

      data.append('TABLE_NAME', 'DISASTER_CLAIM')
      if (id) {
        data.append('DISASTER_CLAIM_ID', id)
      }
      if (status && !strcmp(status, '0')) {
        data.append('STATUS', status)
      }
      if (target && !strcmp(target, '0')) {
        data.append('TARGET', target)
      }
      if (isValidArray(disasterObjIds, 1)) {
        data.append('DISASTER_ID', disasterObjIds)
      }

      const url = `${window.server}/WsPdna/getDisasterClaimsWithMultipleFiltersOrgUnit/${session}`

      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data, this.context)
            this.showClaimInitialGrid()
          }
        } else {
          ComponentManager.cleanComponentReducerState(`${tableName}_GRID`)
          const gridConfig = `/ReactElements/getTableFieldList/${session}/${tableName}`
          const grid = <ExportableGrid className='disaster-claims-grid' gridType='SEARCH_GRID_DATA' key={`${tableName}_GRID`} id={`${tableName}_GRID`} configTableName={gridConfig}
            dataTableName={res.data} toggleCustomButton customButton={this.changeDisasterClaimStatusPrompt}
            customButtonLabel={getMainLabel('change_disaster_claim_status', this.context)} customButtonClassName='w-auto' onRowClickFunct={this.onClaimRowClick}
            enableMultiSelect onSelectChangeFunct={this.handleRowSelection} minColumnWidth={140} minHeight={220} floatDownloadBtnsToRight
            customSelectedRowStyle={selectedRowStyle} customToolbarDescription={getMainLabel('saved_disaster_claims', this.context)}
          />
          this.setState({ grid: undefined }, () => this.setState({ grid }))
          store.dispatch({ type: 'RESET_THE_DISASTER__OBJ_ID' });
        }
      }).catch(err => {
        const { response } = err
        handleErrorResponse(response, this.context)
        this.showClaimInitialGrid()
      })
    }
  }

  changeDisasterClaimStatusPrompt = () => {
    const { session, selectedGridRows } = this.props
    const selectOneRowLabel = getMainLabel('select_at_least_one_grid_row', this.context)
    const changeDisasterClaimStatusPromptLabel = getMainLabel('change_disaster_claim_status_prompt', this.context)

    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', selectOneRowLabel)
    } else {
      let objectIds = []
      selectedGridRows.forEach(row => objectIds.push(row['DISASTER_CLAIM.OBJECT_ID']))
      alertUser(true, 'info', changeDisasterClaimStatusPromptLabel + '?', null,
        () => this.changeDisasterClaimStatus(objectIds, session), () => { },
        true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  }

  changeDisasterClaimStatus = (selectedObjIds, session) => {
    this.setState({ loading: true })
    const url = `${window.server}/WsPdna/changeDisasterClaimStatus/${session}`
    let data = new URLSearchParams()
    data.append('objectId', selectedObjIds)
    const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      this.setState({ loading: false })
      if (res.data) {
        const resType = res.data?.type?.toLowerCase() || 'info'
        if (strcmp(resType, 'error')) {
          handleErrorResponse(res.data, this.context)
        } else {
          alertUser(true, resType, res.data.title || '', res.data.message || '')
          if (strcmp(res.data.type, 'success')) {
            this.reloadGrid()
          }
        }
      }
    }).catch(err => {
      this.setState({ loading: false })
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  reloadGrid = () => {
    const { tableName } = this.state
    GridManager.reloadGridData(`${tableName}_GRID`)
    ComponentManager.setStateForComponent(`${tableName}_GRID`, 'selectedIndexes', [])
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
  }

  onClaimRowClick = (id, idx, row) => {
    const { tableName } = this.state
    selectObject(id, row)
    setTimeout(selectObject(id, row), 500)
    const objectId = row[`${tableName}.OBJECT_ID`]
    const disasterClaimId = row[`${tableName}.DISASTER_CLAIM_ID`]
    const status = row[`${tableName}.STATUS`].toLowerCase()
    const target = row[`${tableName}.TARGET`]
    const locationObjectId = row[`${tableName}.LOCATION_OBJ_ID`]
    hashHistory.push(`/main/dala/claim/${objectId}/${disasterClaimId}/${status}/${target}`)
    store.dispatch({ type: 'GET_THE_CLAIM_LOCATION_OBJ_ID', payload: locationObjectId })
    store.dispatch({ type: 'GET_THE_CLAIM_OBJECT_TYPE_ID', payload: row[`${tableName}.OBJECT_TYPE`] })
  }

  render() {
    const { grid, form, loading, disasterSearchModal, disasterModal } = this.state

    return <div id='container' className='height-90-percent'>
      <div id='top-container' className='mt-3 mx-5'>
        <div className='row'>
          <div className='col-md-12 d-flex flex-row justify-content-center'>{this.generateTargetTypesContainer()}</div>
        </div>
        <div className={`searchGridHolder-sm`}>
          <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2'>{this.generateSearchForm()}</div>
          <div className='col-md-12 mt-n2 mb-2'>{grid}</div>
        </div>
      </div>
      <div id='bottom-container' className='entity-form-and-grid-container disaster mt-1 mx-5'>
        <div className='row'>
          <div className='col-md-12 mt-3 disaster'>{form}</div>
        </div>
      </div>
      {disasterSearchModal}
      {disasterModal}
      {loading && <Loading />}
    </div>
  }
}

Claim.contextTypes = {
  intl: PropTypes.object.isRequired
}

Claim.propTypes = {
  session: PropTypes.string,
  selectedGridRows: PropTypes.array,
  disasterTypeCodeList: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
  disasterTypeCodeList: state.codes.codeList,
  userGroups: state.permissions.groups,
  disasterObjId: state.disasterObjId.disasterObjId
})

export default connect(mapStateToProps)(Claim)
