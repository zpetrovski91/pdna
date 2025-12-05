import {
  React, PropTypes, ComponentManager, GridManager, ExportableGrid, GenericForm, Modal, Loading, DependencyDropdown,
  elements, axios, createHashHistory, redux, connect
} from 'perun-core'
const hashHistory = createHashHistory()
const { store, lastSelectedItem } = redux
const { alertUser } = elements
import Map from '../Map/Map'
import { DisasterDetails } from './'
import { DisasterFormWrapper, DisasterClaimFormWrapper } from '../../containers/FormWrappers'
import { ddVerbPath, selectedRowStyle } from '../../config/config'
import { logOutAfterInvalidSession, handleErrorResponse } from '../../helpers/handleErrorResponse'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { strcmp, isValidArray, handleRowSelection, jsonToURI, flattenObject, resetFormSaveState } from '../../helpers/utils'
import { getLocationDependencyDropdownProps } from '../../helpers/location'
import { getCoordinates } from '../../helpers/coordinates'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import getCodeList from '../../helpers/getCodeList'
import icons from '../../svg/icons'
import DisasterDetailsModal from './DisasterDetailsModal'
import DisasterIndicatorsModal from './DisasterIndicatorsModal'
let objId = undefined

class DisasterType extends React.Component {
  constructor(props) {
    super(props)
    this.myRef = React.createRef();
    this.state = {
      loading: false,
      grid: undefined,
      form: undefined,
      showMap: false,
      disasterClaimTargetSelectionModal: undefined,
      showEntityDropdown: false,
      disasterClaimFormModal: undefined,
      name: '',
      dateFrom: '',
      dateTo: '',
      locationName: '',
      locationObjId: '',
      type: '',
      specific: '',
      tableName: 'DISASTER',
      secondaryTableName: 'DISASTER_CLAIM',
      tertiaryTableName: 'ENTITY',
      disasterTypeCodeList: 'DISASTER_MAINCLASS',
      disasterTypes: undefined,
      locationModal: undefined,
      displayDalsPerRegion: false,
      showDetailsDD: false,
      selectedDetailsType: '',
      showDetailsModal: false,
      showIndicatorsModal: false,
      controlRemoveBtn: true,
      isBtnActive: true,
    }
  }

  componentDidMount() {
    const { session } = this.props
    const { tableName } = this.state
    this.setRemove();
    store.dispatch(lastSelectedItem('resetState'))
    getObjectTypeId(session, tableName)
    this.displayDisasterTypeForm()
    getCodeList(this.props.session, this.state.disasterTypeCodeList)
    transformTheIdScreen('disaster_management', this.context)
  }

  setRemove = (value) => {
    this.setState({ controlRemoveBtn: value })
    this.showDisasterTypeInitialGrid()
  }

  UNSAFE_componentWillReceiveProps(nextProps) {
    const { secondaryModalIsActive, weAreRegisteringAClaimFromDisasterManagement } = nextProps
    if ((this.props.secondaryModalIsActive !== secondaryModalIsActive) && secondaryModalIsActive && !weAreRegisteringAClaimFromDisasterManagement) {
      store.dispatch({ type: 'SHOULD_SEARCH_MODAL_CLOSE_ON_ESC', payload: false })
    } else if ((this.props.secondaryModalIsActive !== secondaryModalIsActive) && !secondaryModalIsActive) {
      store.dispatch({ type: 'SHOULD_SEARCH_MODAL_CLOSE_ON_ESC', payload: true })
    }
  }

  componentWillUnmount() {
    const { tableName } = this.state
    ComponentManager.cleanComponentReducerState(`${tableName}_GRID`)
    ComponentManager.setStateForComponent(`${tableName}_GRID`, null, { rowClicked: undefined, selectedIndexes: [] })
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
    store.dispatch({ type: 'RESET_THE_CODE_LIST' })
    store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
    store.dispatch({ type: 'RESET_THE_DISASTER_COORDINATES' })
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME' })
    document.removeEventListener('mousedown', this.handleClickOutside);
  }


  generateSearchForm = () => {
    const { disasterTypeCodeList } = this.props
    const { name, dateFrom, dateTo, locationName, type, specific, disasterTypes, tableName } = this.state

    return <div id='search-form' className={'form-sm'}>
      <div id='search-values' className={'values-container-secondary-sm'}>
        <div id='type-search-input' className='mr-2'>
          <label htmlFor='type' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'type', this.context)}
          </label>
          <select id='type' name='type' className='form-control no-border-radius' onChange={this.onTypeChange} onKeyDown={this.handleSearchByTheEnterKey} value={type}>
            <option selected value='0'>{getMainLabel('select_a_class', this.context)}</option>
            {disasterTypeCodeList && Object.keys(disasterTypeCodeList).map((key, index) => (
              <option key={key} value={key}>{Object.values(disasterTypeCodeList)[index]}</option>
            ))}
          </select>
        </div>
        {disasterTypes && <div id='specific-disaster-search-input' className='mr-2'>
          <label htmlFor='specific' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'specific', this.context)}
          </label>
          <select id='specific' name='specific' className='form-control no-border-radius' onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey} value={specific}>
            <option selected value='0'>{getMainLabel('select_a_type', this.context)}</option>
            {disasterTypes && Object.keys(disasterTypes).map((key, index) => (
              <option key={key} value={key}>{Object.values(disasterTypes)[index]}</option>
            ))}
          </select>
        </div>}
        <div id='name-search-input' className='mr-2'>
          <label htmlFor='name' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'name', this.context)}
          </label>
          <input type='text' name='name' id='name' className='form-control' style={{ borderTopRightRadius: '0', borderBottomRightRadius: '0' }}
            value={name} onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey}
          />
        </div>
        <div id='date-from-search-input' className='mr-2'>
          <label htmlFor='dateFrom' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'date_from', this.context)}
          </label>
          <input type='date' name='dateFrom' id='dateFrom' className='form-control no-border-radius' value={dateFrom} onChange={this.onChange} />
        </div>
        <div id='date-to-search-input' className='mr-2'>
          <label htmlFor='dateTo' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'date_to', this.context)}
          </label>
          <input type='date' name='dateTo' id='dateTo' className='form-control no-border-radius' value={dateTo} onChange={this.onChange} />
        </div>
        <div id='location-search-input' className='mr-2'>
          <label htmlFor='locationName' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'location', this.context)}
          </label>
          <input type='text' readOnly name='locationName' id='locationName' className={`form-control no-border-radius clickable-input-sm`}
            placeholder={getMainLabel('search_for_a_location', this.context)} title={getMainLabel('click_to_search_for_a_location', this.context)}
            value={locationName} onChange={this.onChange} onClick={this.onInputClick}
          />
        </div>
        <div id='search-button-container'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
        </div>
      </div>
    </div>
  }

  getDependentDropdown = selectedType => {
    const { session } = this.props
    const { tableName } = this.state
    const wsPath = `WsPdna/getDependentDropdown/${session}/${tableName}/${selectedType}`
    const url = `${window.server}/${wsPath}`
    axios.get(url).then(res => {
      if (res.data?.data && isValidArray(res.data.data?.items, 1)) {
        const disasterTypes = {}
        res.data.data.items.forEach(disasterType => Reflect.set(disasterTypes, disasterType.CODE_VALUE, disasterType.LBL_TRANSL))
        this.setState({ disasterTypes })
      } else {
        this.setState({ disasterTypes: undefined })
      }
    }).catch(err => console.error(err))
  }

  showMap = () => {
    const { selectedGridRows, disasterCoordinates } = this.props
    if (this.state.showMap) {
      return false
    } else {
      if (!isValidArray(selectedGridRows, 1)) {
        alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', this.context))
      } else if (isValidArray(selectedGridRows, 2)) {
        alertUser(true, 'info', getMainLabel('select_only_one_grid_row', this.context))
      } else {
        if (isValidArray(disasterCoordinates?.coordinates, 1)) {
          this.setState({ showMap: true })
        } else {
          alertUser(true, 'info', getMainLabel('no_valid_coordinates_found', this.context))
        }
      }
    }
  }

  closeMap = () => this.setState({ showMap: false })

  showDisasterTypeInitialGrid = () => {
    let btnArray = [
      {
        name: getMainLabel('show_dal_calculations_per_region', this.context),
        action: () => this.displayDalDetails('details'),
        id: "w-auto",
      },
      {
        name: getMainLabel('dlindicators', this.context),
        action: () => this.displayDalDetails('indicators'),
        id: "dl_indicators_btn",
      },
      {
        name: getMainLabel('remove_disaster', this.context),
        action: () => this.removeDisasterTypesPrompt(),
        id: "w-auto",
      }
    ];
   
    const { session } = this.props
    const { tableName } = this.state
    const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/${tableName}/0`
    const gridData = `/WsPdna/getDataFilteredByOrgUnits/${session}/${tableName}/0`
    const gridId = `${tableName}_GRID`
    const grid =
      <ExportableGrid
        className='disasters-grid'
        gridType='READ_URL'
        key={gridId} id={gridId}
        configTableName={gridConfig}
        dataTableName={gridData}
        onRowClickFunct={this.onDisasterTypeRowClick}
        toggleCustomButton
        customButton={this.showMap}
        customButtonLabel={getMainLabel('show_map', this.context)}
        customButtonClassName='w-auto'
        additionalButton={this.displayDisasterClaimTargetSelectionModal}
        additionalButtonLabel={getMainLabel('add_claim', this.context)}
        additionalButtonClassName='w-auto'
        buttonsArray={btnArray}
        onSelectChangeFunct={this.handleRowSelection}
        minHeight={200}
        floatDownloadBtnsToRight
        customSelectedRowStyle={selectedRowStyle}
        customToolbarDescription={getMainLabel('saved_disasters', this.context)}
      />

    ComponentManager.cleanComponentReducerState(gridId)
    this.setState({ grid: undefined }, () => this.setState({ grid }))
  }

  handleRowSelection = (selectedRows, gridId) => {
    handleRowSelection(selectedRows, gridId)
  }

  displayDalDetails = (btnType) => {
    const { selectedGridRows } = this.props
    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', this.context))
    } else if (isValidArray(selectedGridRows, 2)) {
      alertUser(true, 'info', getMainLabel('select_only_one_grid_row', this.context))
    } else {
      if (btnType === 'details') {
        document.addEventListener('mousedown', this.handleClickOutside);
        this.setState({ showDetailsDD: !this.state.showDetailsDD })
      } else if (btnType === 'indicators') {
        this.setState({ showIndicatorsModal: true })
      }
    }
  }

  displayDisasterTypeForm = () => {
    const { session } = this.props
    const { tableName, type, specific } = this.state
    ComponentManager.setStateForComponent(`${tableName}_GRID`, null, { rowClicked: undefined, selectedIndexes: [] })
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
    const formDataWsPath = `WsPdna/getTableFormData/${session}/0/${tableName}`
    const formDataUrl = `${window.server}/${formDataWsPath}`
    let formData = {}
    if (type && !strcmp(type, '0')) {
      const selectedTypeObj = { TYPE: type }
      Object.assign(formData, selectedTypeObj)
    }
    if (specific && !strcmp(specific, '0')) {
      const selectedSpecificObj = { TYPE_CODELIST: specific }
      Object.assign(formData, selectedSpecificObj)
    }
    const data = jsonToURI(formData)
    const reqConfig = { method: 'post', data, url: formDataUrl, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          handleErrorResponse(res.data, this.context)
        } else {
          const urlSaveForm = `${window.server}/WsPdna/registerDisaster/${session}/0`
          const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/0`
          const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/0`
          const formId = `${tableName}_FORM`
          const form = <GenericForm params='FORM_DATA' tableName={tableName} key={formId} id={formId} minHeight={550} method={formMethod}
            uiSchemaConfigMethod={uiSchema} tableFormDataMethod={res.data?.data} ddVerbPath={ddVerbPath} hideBtns='closeAndDelete'
            inputWrapper={DisasterFormWrapper} addSaveFunction={(e) => this.saveDisasterTypeForm(e, urlSaveForm, formId, '0', session)}
            triggerAutoDependentDropdownOnChange={isValidArray(Object.keys(res.data?.data), 1)}
          />

          ComponentManager.cleanComponentReducerState(formId)
          this.setState({ form: undefined, displayDalsPerRegion: false }, () => this.setState({ form }))
        }
      }
    }).catch(err => {
      handleErrorResponse(err.response, this.context)
    })
  }

  displaySelectedDisasterForm = (disasterObjId, disasterLocationObjId) => {
    const { session } = this.props
    const { tableName } = this.state
    const formDataWsPath = `WsPdna/getTableFormData/${session}/${disasterObjId}/${tableName}`
    const formDataUrl = `${window.server}/${formDataWsPath}`
    const reqConfig = { method: 'post', url: formDataUrl, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          handleErrorResponse(res.data, this.context)
        } else {
          const urlSaveForm = `${window.server}/WsPdna/registerDisaster/${session}/${disasterObjId}`
          const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/0`
          const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/0`
          const formId = `${tableName}_FORM`
          const form = <GenericForm params='FORM_DATA' tableName={tableName} key={formId} id={formId}
            method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={res.data?.data} ddVerbPath={ddVerbPath}
            addSaveFunction={(e) => this.saveDisasterTypeForm(e, urlSaveForm, formId, disasterLocationObjId, session)}
            addCloseFunction={() => this.displayDisasterTypeForm()} inputWrapper={DisasterFormWrapper} hideBtns='delete'
          />

          ComponentManager.cleanComponentReducerState(formId)
          this.setState({ form: undefined, displayDalsPerRegion: false }, () => this.setState({ form }))
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  saveDisasterTypeForm = (e, url, formId, disasterLocationObjId, session) => {
    const { tableName } = this.state
    if (e && url) {
      let formData = ComponentManager.getStateForComponent(formId, 'formTableData')
      if (!formData.LOCATION_OBJ_ID || formData.LOCATION_OBJ_ID === 0) {
        formData.LOCATION_OBJ_ID = disasterLocationObjId
      }
      if (!formData.DATE_TO) {
        formData.DATE_TO = '9999-12-31'
      }
      const data = jsonToURI(flattenObject(formData))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              handleErrorResponse(res.data, this.context)
              this.resetDisasterTypeSaveState()
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => {
              GridManager.reloadGridData(`${tableName}_GRID`)
              this.displayDisasterTypeForm()
            })
            this.resetDisasterTypeSaveState()
            ComponentManager.setStateForComponent(`${tableName}_GRID`, null, { rowClicked: undefined, selectedIndexes: [] })
            store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
          }
        }
      }).catch(err => {
        const { response } = err
        handleErrorResponse(response, this.context)
        this.resetDisasterTypeSaveState()
      })
    }
  }

  resetDisasterTypeSaveState = () => resetFormSaveState(this.state.tableName)

  displayDisasterClaimTargetSelectionModal = () => {
    const { selectedGridRows } = this.props
    const { secondaryTableName, tertiaryTableName } = this.state
    const targetSelectors = <ul className='nav nav-pills justify-content-center'>
      <li id='location' className='nav-item' style={{ display: 'flex', width: '35vh' }}>
        <button className='nav-link h5 mb-0 svgHolder' onClick={() => this.displayDisasterClaimFormModal('location')}>
          {icons.location}{getTableLabel(secondaryTableName.toLowerCase(), `target.location`, this.context)}
        </button>
      </li>
      <li id='entity' className='nav-item' style={{ display: 'flex', width: '35vh' }}>
        <div id='entity-dropdown-holder' className='btn-group' style={{ width: '35vh' }}>
          <button id='entity-dropdown-toggle' className={`nav-link h5 mb-0 svgHolder dropdown-toggle`}
            onClick={() => { }}>{icons.legalEntityIcon}{getTableLabel(tertiaryTableName.toLowerCase(), 'select_entity_type', this.context)}
          </button>
          <div id='entity-dropdown' className='dropdown-menu'>
            <span style={{ fontWeight: '600' }} className='pl-3'>{icons.legalSvg}{getMainLabel('legal_entity', this.context)}</span>
            <div className='dropdown-divider'></div>
            <button className={`dropdownItemStyle-sm dropdown-item`}
              onClick={() => this.displayDisasterClaimFormModal('legal')}>{getMainLabel('new_legal_entity', this.context)}</button>
            <button className={`dropdownItemStyle-sm dropdown-item`}
              onClick={() => this.displayDisasterClaimFormModal('existing_legal')}>{getMainLabel('existing_legal_entity', this.context)}</button>
            <div className='dropdown-divider'></div>
            <span style={{ fontWeight: '600' }} className='pl-3'>{icons.userIcon}{getMainLabel('physical_entity', this.context)}</span>
            <div className='dropdown-divider'></div>
            <button className={`dropdownItemStyle-sm dropdown-item`}
              onClick={() => this.displayDisasterClaimFormModal('physical')}>{getMainLabel('new_physical_entity', this.context)}</button>
            <button className={`dropdownItemStyle-sm dropdown-item`}
              onClick={() => this.displayDisasterClaimFormModal('existing_physical')}>{getMainLabel('existing_physical_entity', this.context)}</button>
          </div>
        </div>
      </li>
    </ul>

    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', this.context))
    } else if (isValidArray(selectedGridRows, 2)) {
      alertUser(true, 'info', getMainLabel('select_only_one_grid_row', this.context))
    } else {
      this.setState({
        disasterClaimTargetSelectionModal: <Modal modalTitle={getMainLabel('select_a_target', this.context)} modalSize={50}
          closeModal={() => this.closeDisasterClaimTargetSelectionModal()} modalContent={targetSelectors} classBody='disaster-claim-target-selector-modal'
        />
      })
    }
  }

  closeDisasterClaimTargetSelectionModal = () => this.setState({ disasterClaimTargetSelectionModal: undefined })

  displayDisasterClaimFormModal = target => {
    this.closeDisasterClaimTargetSelectionModal()
    const { session, selectedGridRows } = this.props
    const { tableName, secondaryTableName } = this.state
    const disasterName = selectedGridRows[0][`${tableName}.NAME`]
    const disasterObjId = selectedGridRows[0][`${tableName}.OBJECT_ID`]
    const formData = { DISASTER_NAME: disasterName }
    const urlSaveForm = `${window.server}/WsPdna/registerDisasterClaim/${session}/0`
    const uiSchema = `/WsPdna/getTableUISchema/${session}/${secondaryTableName}/disaster-${target}`
    const formMethod = `/WsPdna/getTableJSONSchema/${session}/${secondaryTableName}/disaster-${target}`
    const formId = `${secondaryTableName}_FORM`
    const form = <GenericForm params='FORM_DATA' tableName={secondaryTableName} key={formId} id={formId}
      method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={formData} ddVerbPath={ddVerbPath} inputWrapper={DisasterClaimFormWrapper}
      addSaveFunction={(e) => this.saveDisasterClaimForm(e, urlSaveForm, formId, disasterObjId, tableName, session)} hideBtns='closeAndDelete'
    />

    store.dispatch({
      type: 'WE_ARE_REGISTERING_A_CLAIM_FROM_DISASTER_MANAGEMENT', payload: {
        weAreRegisteringAClaimFromDisasterManagement: true, selectedDisasterName: disasterName
      }
    })

    store.dispatch({ type: 'SELECTED_TARGET_TYPE', payload: target })

    let modalSize = 50
    if (window.screen.width <= 900 && window.screen.width > 768) {
      modalSize = 80
    } else if (window.screen.width <= 768 && window.screen.width >= 650) {
      modalSize = 90
    }

    this.setState({
      disasterClaimFormModal: <Modal modalTitle={getMainLabel('register_disaster_claim', this.context)} modalSize={modalSize}
        closeModal={() => this.closeDisasterClaimFormModal()} modalContent={form}
      />
    })
  }

  closeDisasterClaimFormModal = () => {
    this.setState({ disasterClaimFormModal: undefined })
    store.dispatch({
      type: 'WE_ARE_REGISTERING_A_CLAIM_FROM_DISASTER_MANAGEMENT', payload: {
        weAreRegisteringAClaimFromDisasterManagement: false, selectedDisasterName: ''
      }
    })
  }

  saveDisasterClaimForm = (e, url, formId, disasterObjId, tableName, session) => {
    if (e && url) {
      const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
      formData.DISASTER_ID = disasterObjId
      // formData.LOCATION_OBJ_ID = this.props.locationObjId
      const data = jsonToURI(flattenObject(formData))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              handleErrorResponse(res.data, this.context)
              this.resetDisasterClaimSaveState()
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => {
              GridManager.reloadGridData(`${tableName}_GRID`)
              this.closeDisasterClaimFormModal()
            })
            this.resetDisasterClaimSaveState()
            ComponentManager.setStateForComponent(`${tableName}_GRID`, null, {
              rowClicked: undefined, selectedIndexes: []
            })
            store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
          }
        }
      }).catch(err => {
        const { response } = err
        handleErrorResponse(response, this.context)
        this.resetDisasterClaimSaveState()
      })
    }
  }

  resetDisasterClaimSaveState = () => resetFormSaveState(this.state.secondaryTableName)

  onInputClick = e => {
    e.preventDefault()
    const { rootLocation } = this.props
    const dependencyDropdownProps = getLocationDependencyDropdownProps(rootLocation.value)
    const title = getMainLabel('search_for_a_location', this.context)
    const modalContent = <div className='h4 text-center'>
      <DependencyDropdown {...dependencyDropdownProps} />
      <div className='h6 mt-2 mb-n2 btn_location'>
        <button type='button' className='btn-success btn_save_form' onClick={this.selectLocation}>{getMainLabel('select_the_location', this.context)}</button>
      </div>
    </div>
    this.setState({ locationModal: <Modal modalTitle={title} modalSize={60} modalContent={modalContent} closeModal={() => this.closeLocationSelectionModal(true)} /> })
  }

  closeLocationSelectionModal = resetState => {
    this.setState({ locationModal: undefined })
    if (resetState) {
      store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
    }
  }

  selectLocation = () => {
    const { locationObjId } = this.props
    let selectedLocationName = ''
    const stateInput = document.getElementById('root_location.info_LEVEL_1')
    const regionInput = document.getElementById('root_location.info_LEVEL_2')
    const municInput = document.getElementById('root_location.info_LEVEL_3')
    const communInput = document.getElementById('root_location.info_LEVEL_4')

    if (stateInput.value && !regionInput.value && !municInput && !communInput) {
      const selectedIndex = stateInput.selectedIndex
      selectedLocationName = stateInput.options[selectedIndex].text
    }

    if (regionInput.value && !municInput.value && !communInput) {
      const selectedIndex = regionInput.selectedIndex
      selectedLocationName = regionInput.options[selectedIndex].text
    }
    if (municInput && municInput.value && !communInput.value) {
      const selectedIndex = municInput.selectedIndex
      selectedLocationName = municInput.options[selectedIndex].text
    }
    if (communInput && communInput.value) {
      const selectedIndex = communInput.selectedIndex
      selectedLocationName = communInput.options[selectedIndex].text
    }

    if (selectedLocationName && locationObjId) {
      this.setState({ locationObjId, locationName: selectedLocationName })
      this.closeLocationSelectionModal(false)
    }

  }

  onChange = e => this.setState({ [e.target.name]: e.target.value })

  onTypeChange = e => {
    this.setState({ [e.target.name]: e.target.value, specific: '' })
    this.getDependentDropdown(e.target.value)
  }

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      e.preventDefault()
      this.handleSearch()
    }
  }

  handleSearch = () => {
    const { session } = this.props
    const { name, dateFrom, dateTo, locationObjId, type, specific, tableName } = this.state
    this.closeMap()
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
    if (!name && !dateFrom && !dateTo && !locationObjId && (!type || strcmp(type, '0')) && (!specific || strcmp(specific, '0'))) {
      return
    } else {
      const data = new URLSearchParams()
      if (name) {
        data.append('NAME', name)
      }
      if (type && !strcmp(type, '0')) {
        data.append('TYPE', type)
      }
      if (locationObjId) {
        data.append('LOCATION_OBJ_ID', Number(locationObjId))
      }
      if (dateFrom || dateTo) {
        if (dateFrom && dateTo) {
          data.append('DATE_FROM', dateFrom)
          data.append('DATE_TO', dateTo)
        } else {
          const labelCode = dateFrom ? 'date_to' : 'date_from'
          alertUser(true, 'info', getMainLabel(`enter_the_${labelCode}`, this.context))
          return
        }
      }
      if (specific && !strcmp(specific, '0')) {
        data.append('TYPE_CODELIST', specific)
      }
      data.append('TABLE_NAME', 'DISASTER')
      const url = `${window.server}/WsPdna/getDisasterClaimsWithMultipleFiltersOrgUnit/${session}`
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              handleErrorResponse(res.data, this.context)
              this.showDisasterTypeInitialGrid(this.state.controlRemoveBtn)
            }
          } else {
            // let obj = [
            //   {
            //     name: getMainLabel('dlindicators', this.context),
            //     action: () => this.displayDalDetails('indicators'),
            //     id: "dl_indicators_btn",
            //   },
            // ];
            ComponentManager.cleanComponentReducerState(`${tableName}_GRID`)
            const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/${tableName}/0`
            const gridId = `${tableName}_GRID`
            let btnArray = [
              {
                name: getMainLabel('show_dal_calculations_per_region', this.context),
                action: () => this.displayDalDetails('details'),
                id: "w-auto",
              },
              {
                name: getMainLabel('dlindicators', this.context),
                action: () => this.displayDalDetails('indicators'),
                id: "dl_indicators_btn",
              },
              {
                name: getMainLabel('remove_disaster', this.context),
                action: () => this.removeDisasterTypesPrompt,
                id: "w-auto",
              }
            ];

            const grid =
              <ExportableGrid
                className='disasters-grid'
                gridType='SEARCH_GRID_DATA'
                key={gridId}
                id={gridId}
                configTableName={gridConfig}
                dataTableName={res.data}
                toggleCustomButton
                customButton={this.showMap}
                customButtonLabel={getMainLabel('show_map', this.context)}
                customButtonClassName='w-auto'
                additionalButton={this.displayDisasterClaimTargetSelectionModal}
                additionalButtonLabel={getMainLabel('add_claim', this.context)}
                additionalButtonClassName='w-auto'
                onSelectChangeFunct={this.handleRowSelection}
                minHeight={200}
                floatDownloadBtnsToRight
                customSelectedRowStyle={selectedRowStyle}
                customToolbarDescription={getMainLabel('saved_disasters', this.context)}
                onRowClickFunct={this.onDisasterTypeRowClick}
                buttonsArray={btnArray}
              />
            this.setState({ grid: undefined }, () => this.setState({ grid }))
          }
        }
      }).catch(err => {
        const { response } = err
        handleErrorResponse(response, this.context)
        this.showDisasterTypeInitialGrid(this.state.controlRemoveBtn)
      })
    }
    ComponentManager.setStateForComponent(`${tableName}_GRID`, null, {
      onRowClickFunct: this.onDisasterTypeRowClick,
    })
  }

  removeDisasterTypesPrompt = () => {
    const { session, selectedGridRows } = this.props
    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', this.context))
    } else {
      let objectIds = []
      selectedGridRows.forEach(row => objectIds.push(row['DISASTER.OBJECT_ID']))
      alertUser(true, 'warning', getMainLabel('remove_disasters_prompt', this.context) + '?', null,
        () => this.removeDisasterTypes(objectIds, session), () => { }, true,
        getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  }

  removeDisasterTypes = (selectedObjIds, session) => {
    this.setState({ loading: true })
    const url = `${window.server}/WsPdna/invalidateDisaster/${session}`
    let data = new URLSearchParams()
    data.append('objIds', selectedObjIds)
    const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res.data) {
        this.setState({ loading: false })
        if (res.data.type && strcmp(res.data.type, 'error')) {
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

  onDisasterTypeRowClick = (id, idx, row) => {
    const { session } = this.props
    const { tableName, showMap } = this.state
    if (showMap) {
      this.setState({ showMap: false })
    }
    const disasterObjId = row[`${tableName}.OBJECT_ID`]
    objId = row[`${tableName}.OBJECT_ID`]
    const disasterLocationObjId = row[`${tableName}.LOCATION_OBJ_ID`]
    ComponentManager.setStateForComponent(id, 'selectedIndexes', [idx])
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[row], id] })
    this.displaySelectedDisasterForm(disasterObjId, disasterLocationObjId)
    getCoordinates(session, disasterObjId, this.context, hashHistory, tableName)
  }

  handleClickOutside = (event) => {
    if (this.myRef && !this.myRef.current.contains(event.target)) {
      if (!event.target.closest('.dal-details-modal')) {
        this.setState({ showDetailsDD: false })
        document.removeEventListener('mousedown', this.handleClickOutside);
      }
    }
  }
  toggleActiveState = () => {
    this.setState(state => ({ isBtnActive: !state.isBtnActive }));
  };

  render() {
    const { loading, grid, form, showDetailsModal, selectedDetailsType, showMap, disasterClaimFormModal, disasterClaimTargetSelectionModal, locationModal, displayDalsPerRegion, tableName, showIndicatorsModal, isBtnActive } = this.state
    let bottomContainerClassNames = ['entity-form-and-grid-container mt-1 mx-5']
    if (displayDalsPerRegion) {
      bottomContainerClassNames.push(' dals-per-region-container h-50 d-inline-block')
    }

    return <div id='container' className='height-90-percent dal-details-parent'>
      {this.state.showDetailsDD && <div ref={this.myRef} className={`dal-details-dd  ${showDetailsModal && 'dal-details-dd-while-modal'}`}>
        <ul>
          <li className={selectedDetailsType === "Region" && 'active-dd-item'} onClick={() => this.setState({ selectedDetailsType: 'Region', showDetailsModal: true })}>{getMainLabel('dal_details_region', this.context)}</li>
          <li className={selectedDetailsType === "Case" && 'active-dd-item'} onClick={() => this.setState({ selectedDetailsType: 'Case', showDetailsModal: true })}>{getMainLabel('case', this.context)}</li>
          <li className={selectedDetailsType === "Category" && 'active-dd-item'} onClick={() => this.setState({ selectedDetailsType: 'Category', showDetailsModal: true })}>{getMainLabel('category', this.context)}</li>
        </ul>
      </div>}
      <div id='bottom-container' className='entity-form-and-grid-container mt-1 mx-5'>
        <div className='nameFormContainer'>
          <div className='row'>
            <div className='col-md-12 mt-3'>
              {!showMap && (
                <div className='resetBtn'>
                  <button
                    id='search'
                    className='reset no-border-radius no-border'
                    onClick={() => this.displayDisasterTypeForm()}
                  >
                    <i className="fas fa-redo-alt" style={{ color: '#ffffff' }}></i>
                  </button>
                </div>)}
              {!showMap && displayDalsPerRegion ? <DisasterDetails /> : !showMap && form}
              {showMap && <div id='map-container' className='map-container disaster-map-container d-flex flex-column flex-wrap'>
                <button id='close-map' className='ml-auto close-btn' onClick={this.closeMap}>&#10799;</button>
                <Map disasterObjId={objId} />
              </div>}
            </div>
          </div>
        </div>
        <div id='top-container' className='mt-3 mx-5'>
          <div className=' btnResults no-border'>
            <button
              id='show-grid'
              className='showResultBtn no-border'
              onClick={this.toggleActiveState}
            >
              {!isBtnActive ? <><i className="fas fa-plus"></i> {getMainLabel('show_result', this.context)}</> : <><i className="fas fa-minus"></i> {getMainLabel('hide_result', this.context)}</>}
            </button>
          </div>
        </div>
        <div className={`searchGridHolder-sm main-search-container ${!isBtnActive ? 'hidden' : ''}`}>
          <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2 main-search-container-form'>{this.generateSearchForm()}</div>
          <div className='col-md-12 mt-n2 mb-2 main-search-container-grid'>{grid}</div>
        </div>
      </div>

      {disasterClaimFormModal}
      {disasterClaimTargetSelectionModal}
      {locationModal}
      {loading && <Loading />}
      {showDetailsModal && <DisasterDetailsModal show={showDetailsModal} setShow={() => this.setState({ showDetailsModal: !showDetailsModal, showDetailsDD: false, selectedDetailsType: '' }, () => document.removeEventListener('mousedown', this.handleClickOutside))} tableName={tableName} selectedDetailsType={selectedDetailsType} />}
      {showIndicatorsModal && <DisasterIndicatorsModal show={showIndicatorsModal} tableName={tableName} setShow={() => this.setState({ showIndicatorsModal: !showIndicatorsModal })} />}
    </div >
  }
}

DisasterType.contextTypes = {
  intl: PropTypes.object.isRequired
}

DisasterType.propTypes = {
  session: PropTypes.string,
  selectedGridRows: PropTypes.array,
  disasterTypeCodeList: PropTypes.object,
  locationObjId: PropTypes.string,
  secondaryModalIsActive: PropTypes.bool,
  weAreRegisteringAClaimFromDisasterManagement: PropTypes.bool,
  disasterCoordinates: PropTypes.array,
  rootLocation: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
  disasterTypeCodeList: state.codes.codeList,
  locationObjId: state.additionalDependentDropdownData.additionalData,
  secondaryModalIsActive: state.modal.secondaryModalIsActive,
  weAreRegisteringAClaimFromDisasterManagement: state.disasterClaimForm.weAreRegisteringAClaimFromDisasterManagement,
  disasterCoordinates: state.coordinates.disasterClaimCoordinates,
  rootLocation: state.rootLocation.location
})

export default connect(mapStateToProps)(DisasterType)
