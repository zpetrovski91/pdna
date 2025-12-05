import { React, PropTypes, ComponentManager, ExportableGrid, Modal, elements, redux, connect } from 'perun-core'
const { store, removeAsyncReducer, dataToRedux } = redux
const { alertUser } = elements
import { SearchModal } from '../'
import { strcmp, disableEvents } from '../../helpers/utils'
import { getMainLabel } from '../../helpers/labels'
import { selectedRowStyle } from '../../config/config'
import ModalLocationWrapper from './ModalLocationWrapper'
class DisasterClaimFormWrapper extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      gridType: 'DISASTER',
      disasterNameInputId: 'root_DISASTER_NAME',
      locationInputId: 'root_LOCATION',
      claimLocationInputId: 'root_DC_LOCATION',
      entityInputId: 'root_ENTITY_NAME',
      claimEntityInputId: 'root_E_NAME',
      entityLocationInputId: 'root_E_LOCATION',
      secondaryGridType: 'ENTITY',
      locationModal: undefined,
      claimLocationModal: undefined,
      disasterSearchModal: undefined,
      entitySearchModal: undefined,
      entityLocationModal: undefined,
      selectedLocationObjId: 0,
      selectedLocationFromDepDropdown: undefined,
      selectedLocationFromDepDropdownObjId: 0,
      disasterObjLocationId: undefined
    }
  }

  componentDidMount() {
    const {
      selectedTargetType, weAreRegisteringAClaimFromDisasterManagement,
      previouslySelectedDisasterName, previouslySelectedDisasterObjId
    } = this.props
    store.dispatch({ type: 'RESET_THE_DISASTER_LOCATION_OBJ_ID', payload: undefined })
    const { locationInputId, claimLocationInputId, disasterNameInputId, entityInputId, claimEntityInputId, entityLocationInputId } = this.state
    this.displayLocationSelectionModal(locationInputId)
    if (weAreRegisteringAClaimFromDisasterManagement) {
      this.transformDisasterNameInput(disasterNameInputId)
      this.displayClaimLocationSelectionModal(claimLocationInputId)
      if (strcmp(selectedTargetType, 'existing_legal') || strcmp(selectedTargetType, 'existing_physical')) {
        this.transformEntityInput(claimEntityInputId)
      } else if (strcmp(selectedTargetType, 'legal') || strcmp(selectedTargetType, 'physical')) {
        this.displayEntityLocationSelectionModal(entityLocationInputId)
      }
    } else {
      this.transformDisasterNameInputSecondary(disasterNameInputId)
      if (strcmp(selectedTargetType, 'existing_legal') || strcmp(selectedTargetType, 'existing_physical')) {
        this.transformEntityInput(entityInputId)
      } else if (strcmp(selectedTargetType, 'legal') || strcmp(selectedTargetType, 'physical')) {
        this.displayEntityLocationSelectionModal(entityLocationInputId)
      }

      if (previouslySelectedDisasterName && previouslySelectedDisasterObjId) {
        this.writeThePreviouslySelectedDisasterValues()
      }
    }
  }

  transformLocationInput = inputId => {
    const placeholderLabel = getMainLabel('search_for_a_location', this.context)
    const titleLabel = getMainLabel('click_to_search_for_a_location', this.context)
    const locationInput = document.getElementById(inputId)
    if (locationInput) {
      locationInput.style.cursor = 'pointer'
      locationInput.setAttribute('placeholder', placeholderLabel)
      locationInput.title = titleLabel
      locationInput.onclick = this.displayLocationSelectionModal
      disableEvents(locationInput)
    }
  }

  transformDisasterNameInput = inputId => {
    const disasterNameInput = document.getElementById(inputId)
    if (disasterNameInput) {
      disasterNameInput.style.cursor = 'help'
      disasterNameInput.title = this.props.selectedDisasterName
      disableEvents(disasterNameInput)
    }
  }

  transformDisasterNameInputSecondary = inputId => {
    const placeholderLabel = getMainLabel('search_for_a_disaster', this.context)
    const titleLabel = getMainLabel('click_here_to_search_for_a_disaster', this.context)
    const disasterNameInput = document.getElementById(inputId)
    if (disasterNameInput) {
      disasterNameInput.style.cursor = 'pointer'
      disasterNameInput.onclick = this.displayDisasterSearchModal
      disasterNameInput.setAttribute('placeholder', placeholderLabel)
      disasterNameInput.title = titleLabel
      disableEvents(disasterNameInput)
    }
  }

  // transformClaimLocationInput = inputId => {
  // const placeholderLabel = getMainLabel('search_for_a_location', this.context)
  // const titleLabel = getMainLabel('click_to_search_for_a_location', this.context)
  // const claimLocationInput = document.getElementById(inputId)
  // if (claimLocationInput) {
  // claimLocationInput.style.cursor = 'pointer'
  // claimLocationInput.setAttribute('placeholder', placeholderLabel)
  // claimLocationInput.title = titleLabel
  // claimLocationInput.onclick = this.displayClaimLocationSelectionModal
  // disableEvents(claimLocationInput)
  // }
  // }

  transformEntityInput = inputId => {
    const placeholderLabel = getMainLabel('search_for_an_entity', this.context)
    const titleLabel = getMainLabel('click_here_to_search_for_an_entity', this.context)
    const entityInput = document.getElementById(inputId)
    if (entityInput) {
      entityInput.style.cursor = 'pointer'
      entityInput.onclick = this.displayEntitySearchModal
      entityInput.setAttribute('placeholder', placeholderLabel)
      entityInput.title = titleLabel
      disableEvents(entityInput)
    }
  }

  transformEntityLocationInput = inputId => {
    const placeholderLabel = getMainLabel('search_for_a_location', this.context)
    const titleLabel = getMainLabel('click_to_search_for_a_location', this.context)
    const entityLocationInput = document.getElementById(inputId)
    if (entityLocationInput) {
      entityLocationInput.style.cursor = 'pointer'
      entityLocationInput.setAttribute('placeholder', placeholderLabel)
      entityLocationInput.title = titleLabel
      entityLocationInput.onclick = this.displayEntityLocationSelectionModal
      disableEvents(entityLocationInput)
    }
  }

  writeThePreviouslySelectedDisasterValues = () => {
    const { formid, previouslySelectedDisasterName, previouslySelectedDisasterObjId } = this.props
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      formData.DISASTER_ID = previouslySelectedDisasterObjId
      formData.DISASTER_NAME = previouslySelectedDisasterName
    }
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    this.props.formInstance.setState({ formTableData: formData })
  }

  displayDisasterSearchModal = () => {
    const { session } = this.props
    const { gridType } = this.state
    let formData = ComponentManager.getStateForComponent(this.props.formid, 'formTableData')
    const modalTitle = getMainLabel(`find_existing_${gridType.toLowerCase()}`, this.context)
    const gridId = 'DISASTER_SEARCH_GRID'
    const gridConfig = `/ReactElements/getTableFieldList/${session}/DISASTER`
    const gridData = `/WsPdna/getAvailableDisasters/${session}/${formData['LOCATION_OBJ_ID'] || 0}`
    const modalContent = (
      <ExportableGrid
        gridType='READ_URL' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={gridData} onRowClickFunct={this.onRowClick}
        minHeight={500} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
      />
    )
    const disasterSearchModal = (
      <Modal modalTitle={modalTitle} modalSize={90} modalContent={modalContent} closeModal={this.closeDisasterSearchModal} forceCloseOnEsc />
    )

    this.setState({ disasterSearchModal })

    // this.setState({
    // disasterSearchModal: <SearchModal gridType={gridType} onRowClick={this.onRowClick} modalTitle={modalTitle}
    // closeModal={this.closeDisasterSearchModal} isSecondary
    // />
    // })
  }

  onRowClick = (id, idx, row) => {
    store.dispatch({ type: 'RESET_THE_DISASTER_LOCATION_OBJ_ID', payload: undefined })
    const { formid } = this.props
    const disasterNameInput = document.getElementById(this.state.disasterNameInputId)
    if (disasterNameInput) {
      disasterNameInput.value = row['DISASTER.NAME']
    }

    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      formData.DISASTER_ID = row['DISASTER.OBJECT_ID']
      formData.DISASTER_NAME = row['DISASTER.NAME']
    }
    store.dispatch({
      type: 'GET_THE_SELECTED_DISASTER_VALUES', payload: { disasterName: row['DISASTER.NAME'], disasterObjId: row['DISASTER.OBJECT_ID'] }
    })

    store.dispatch({ type: 'GOT_THE_DISASTER_LOCATION_OBJ_ID', payload: row['DISASTER.LOCATION_OBJ_ID'] })
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    this.props.formInstance.setState({ formTableData: formData })
    this.closeDisasterSearchModal()

  }

  closeDisasterSearchModal = () => {

    this.setState({ disasterSearchModal: undefined })
    ComponentManager.cleanComponentReducerState('DISASTER_SEARCH_GRID')
    removeAsyncReducer(store, 'DISASTER_SEARCH_GRID')
    dataToRedux(null, 'componentIndex', 'DISASTER_SEARCH_GRID', '')
  }

  displayEntitySearchModal = () => {
    const { selectedTargetType, weAreRegisteringAClaimFromDisasterManagement } = this.props
    const { secondaryGridType } = this.state
    const modalTitle = getMainLabel(`find_existing_${secondaryGridType.toLowerCase()}`, this.context)
    let isSecondary = false
    if (weAreRegisteringAClaimFromDisasterManagement) {
      isSecondary = true
    }

    this.setState({
      entitySearchModal: <SearchModal gridType={secondaryGridType} additionalInfo={selectedTargetType} onRowClick={this.onEntityRowClick}
        modalTitle={modalTitle} closeModal={this.closeEntitySearchModal} isSecondary={isSecondary} entitySearchModal='entitySearchModal'
      />
    })
  }

  onEntityRowClick = (_id, _idx, row) => {
    const { formid } = this.props
    const entityInput = document.getElementById(this.state.entityInputId)
    const claimEntityInput = document.getElementById(this.state.claimEntityInputId)
    if (entityInput) {
      entityInput.value = row['ENTITY.ENTITY_NAME']
    }
    if (claimEntityInput) {
      claimEntityInput.value = row['ENTITY.ENTITY_NAME']
    }

    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      formData.ENTITY_NAME = row['ENTITY.ENTITY_NAME']
      formData.E_NAME = row['ENTITY.ENTITY_NAME']
      formData.ENTITY_OBJ_ID = row['ENTITY.OBJECT_ID']
      formData.ENTITY_TYPE = row['ENTITY.ENTITY_TYPE']
      formData.TARGET = '1'
    }
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    this.props.formInstance.setState({ formTableData: formData })
    this.props.formInstance.onInputChange(formData)
    this.closeEntitySearchModal()
  }

  closeEntitySearchModal = () => {
    this.setState({ entitySearchModal: undefined })
  }

  setSelectedLocationObjIdFromDepDropdown = (selectedLocationObjId) => {
    this.setState({ selectedLocationFromDepDropdownObjId: selectedLocationObjId })
  }

  setSelectedLocationFromDepDropdown = (selectedLocation) => {
    this.setState({ selectedLocationFromDepDropdown: selectedLocation })
  }

  displayLocationSelectionModal = () => {
    this.setState({
      locationModal: <ModalLocationWrapper formid={this.props.formid} formInstance={this.props.formInstance} tableName="DISASTER_CLAIM" selectedTargetType={this.props.selectedTargetType} />

    })
  }

  closeLocationSelectionModal = () => {
    store.dispatch({ type: 'SECONDARY_MODAL_IS_CLOSED' })
    this.setState({
      locationModal: undefined,
      selectedLocationFromDepDropdown: undefined,
      selectedLocationFromDepDropdownObjId: 0,
    })
  }

  selectLocation = () => {
    const { selectedLocationFromDepDropdown, selectedLocationFromDepDropdownObjId } = this.state
    const chooseAtLeastARegionLabel = getMainLabel('choose_at_least_a_region', this.context)
    let selectedLocation = ''
    let selectedLocationName = ''
    let claimTarget = ''
    if (!selectedLocationFromDepDropdown) {
      alertUser(true, 'info', chooseAtLeastARegionLabel)
    } else {
      if (selectedLocationFromDepDropdown.value.length === 4) {
        selectedLocation = selectedLocationFromDepDropdown.value
        selectedLocationName = selectedLocationFromDepDropdown.name
        claimTarget = '3'
      }
      if (selectedLocationFromDepDropdown.value.length === 6) {
        selectedLocation = selectedLocationFromDepDropdown.value
        selectedLocationName = selectedLocationFromDepDropdown.name
        claimTarget = '4'
      }
      if (selectedLocationFromDepDropdown.value.length === 8) {
        selectedLocation = selectedLocationFromDepDropdown.value
        selectedLocationName = selectedLocationFromDepDropdown.name
        claimTarget = '5'
      }
      if (selectedLocationFromDepDropdown.value.length === 10) {
        selectedLocation = selectedLocationFromDepDropdown.value
        selectedLocationName = selectedLocationFromDepDropdown.name
        claimTarget = '6'
      }

      if (selectedLocation) {
        this.writeLocation(selectedLocation, selectedLocationName, claimTarget, selectedLocationFromDepDropdownObjId)
      }
    }
  }

  writeLocation = (selectedLocation, selectedLocationName, claimTarget, locationObjId) => {
    const { formid, selectedTargetType } = this.props
    const { locationInputId } = this.state
    this.setState({ selectedLocationObjId: locationObjId })
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      if (locationObjId) {
        formData.LOCATION_OBJ_ID = Number(locationObjId)
      } else {
        formData.LOCATION_OBJ_ID = Number(selectedLocation)
      }
      formData.LOCATION = selectedLocationName
      if (strcmp(selectedTargetType, 'location')) {
        formData.TARGET = claimTarget
      } else {
        formData.TARGET = '1'
      }
    }
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    this.props.formInstance.setState({ formTableData: formData })

    const locationInput = document.getElementById(locationInputId)
    if (locationInput) {
      locationInput.value = selectedLocationName
    }

    this.closeLocationSelectionModal()
  }

  displayEntityLocationSelectionModal = () => {

    this.setState({
      entityLocationModal: <ModalLocationWrapper formid={this.props.formid} formInstance={this.props.formInstance} tableName="DISASTER_CLAIM" locationInputId='root_E_LOCATION' selectedTargetType={this.props.selectedTargetType} />
    })
  }

  closeEntityLocationSelectionModal = () => {
    store.dispatch({ type: 'SECONDARY_MODAL_IS_CLOSED' })
    this.setState({ entityLocationModal: undefined })
  }

  selectEntityLocation = () => {
    const chooseANextLocationLevelLabel = getMainLabel('choose_a_next_location_level', this.context)
    let selectedLocation = ''
    let selectedLocationName = ''
    const regionInput = document.getElementById('root_location.info_LEVEL_2')
    const municInput = document.getElementById('root_location.info_LEVEL_3')
    const communInput = document.getElementById('root_location.info_LEVEL_4')
    const villageInput = document.getElementById('root_location.info_LEVEL_5')
    if (!regionInput) {
      alertUser(true, 'info', chooseANextLocationLevelLabel)
    } else {
      if (!regionInput.value) {
        alertUser(true, 'info', chooseANextLocationLevelLabel)
      } else {
        if (!regionInput.value) {
          alertUser(true, 'info', chooseANextLocationLevelLabel)
        } else if (!municInput || !municInput.value) {
          alertUser(true, 'info', chooseANextLocationLevelLabel)
        } else if (!communInput || !communInput.value) {
          alertUser(true, 'info', chooseANextLocationLevelLabel)
        } else if (!villageInput || !villageInput.value) {
          alertUser(true, 'info', chooseANextLocationLevelLabel)
        } else {
          if (villageInput && villageInput.value) {
            const selectedIndex = villageInput.selectedIndex
            selectedLocation = villageInput.options[selectedIndex].id
            selectedLocationName = villageInput.options[selectedIndex].text
          }
        }
      }

      if (selectedLocation) {
        this.writeEntityLocation(selectedLocation, selectedLocationName)
      }
    }
  }

  writeEntityLocation = (selectedLocation, selectedLocationName) => {
    const { formid, selectedTargetType } = this.props
    const { entityLocationInputId } = this.state
    const entityType = strcmp(selectedTargetType, 'legal') ? '2' : '1'
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      formData.E_LOCATION_OBJ_ID = Number(selectedLocation)
      formData.E_LOCATION = selectedLocationName
      formData.ENTITY_TYPE = entityType
    }
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    this.props.formInstance.setState({ formTableData: formData })

    const entityLocationInput = document.getElementById(entityLocationInputId)
    if (entityLocationInput) {
      entityLocationInput.value = selectedLocationName
    }

    this.closeEntityLocationSelectionModal()
  }

  displayClaimLocationSelectionModal = () => {
    this.setState({
      claimLocationModal: <ModalLocationWrapper formid={this.props.formid} formInstance={this.props.formInstance} tableName="DISASTER_CLAIM" locationInputId='root_DC_LOCATION' />
    })
  }

  closeClaimLocationSelectionModal = () => {
    store.dispatch({ type: 'SECONDARY_MODAL_IS_CLOSED' })
    this.setState({ claimLocationModal: undefined })
  }

  selectClaimLocation = () => {
    const chooseAtLeastARegionLabel = getMainLabel('choose_at_least_a_region', this.context)
    let selectedLocation = ''
    let selectedLocationName = ''
    let claimTarget = ''
    const regionInput = document.getElementById('root_location.info_LEVEL_2')
    const municInput = document.getElementById('root_location.info_LEVEL_3')
    const communInput = document.getElementById('root_location.info_LEVEL_4')
    const villageInput = document.getElementById('root_location.info_LEVEL_5')
    if (!regionInput) {
      alertUser(true, 'info', chooseAtLeastARegionLabel)
    } else {
      if (!regionInput.value) {
        alertUser(true, 'info', chooseAtLeastARegionLabel)
      } else {
        if (regionInput.value && !municInput.value && !communInput && !villageInput) {
          const selectedIndex = regionInput.selectedIndex
          selectedLocation = regionInput.options[selectedIndex].id
          selectedLocationName = regionInput.options[selectedIndex].text
          claimTarget = '3'
        }
        if (municInput && municInput.value && !communInput.value && !villageInput.value) {
          const selectedIndex = municInput.selectedIndex
          selectedLocation = municInput.options[selectedIndex].id
          selectedLocationName = municInput.options[selectedIndex].text
          claimTarget = '4'
        }
        if (communInput && communInput.value && !villageInput.value) {
          const selectedIndex = communInput.selectedIndex
          selectedLocation = communInput.options[selectedIndex].id
          selectedLocationName = communInput.options[selectedIndex].text
          claimTarget = '5'
        }
        if (villageInput && villageInput.value) {
          const selectedIndex = villageInput.selectedIndex
          selectedLocation = villageInput.options[selectedIndex].id
          selectedLocationName = villageInput.options[selectedIndex].text
          claimTarget = '6'
        }
      }

      if (selectedLocation) {
        this.writeClaimLocation(selectedLocation, selectedLocationName, claimTarget)
      }
    }
  }

  writeClaimLocation = (selectedLocation, selectedLocationName, claimTarget) => {
    const { formid, selectedTargetType } = this.props
    const { claimLocationInputId } = this.state
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      formData.LOCATION_OBJ_ID = Number(selectedLocation)
      formData.DC_LOCATION = selectedLocationName
      if (strcmp(selectedTargetType, 'location')) {
        formData.TARGET = claimTarget
      } else {
        formData.TARGET = '1'
      }
    }
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    this.props.formInstance.setState({ formTableData: formData })

    const claimLocationInput = document.getElementById(claimLocationInputId)
    if (claimLocationInput) {
      claimLocationInput.value = selectedLocationName
    }

    this.closeClaimLocationSelectionModal()
  }

  render() {
    return <>
      {this.props.children}
      {this.state.locationModal}
      {this.state.claimLocationModal}
      {this.state.disasterSearchModal}
      {this.state.entitySearchModal}
      {this.state.entityLocationModal}
    </>
  }
}

DisasterClaimFormWrapper.contextTypes = {
  intl: PropTypes.object.isRequired
}

DisasterClaimFormWrapper.propTypes = {
  session: PropTypes.string,
  weAreRegisteringAClaimFromDisasterManagement: PropTypes.bool,
  selectedDisasterName: PropTypes.string,
  selectedTargetType: PropTypes.string,
  rootLocation: PropTypes.object,
  previouslySelectedDisasterName: PropTypes.string,
  previouslySelectedDisasterObjId: PropTypes.number,
  formid: PropTypes.string,
  formInstance: PropTypes.object,
  children: PropTypes.node
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  weAreRegisteringAClaimFromDisasterManagement: state.disasterClaimForm.weAreRegisteringAClaimFromDisasterManagement,
  selectedDisasterName: state.disasterClaimForm.selectedDisasterName,
  selectedTargetType: state.disasterClaimForm.selectedTargetType,
  rootLocation: state.rootLocation.location,
  previouslySelectedDisasterName: state.disasterClaimMainRegistration.disasterName,
  previouslySelectedDisasterObjId: state.disasterClaimMainRegistration.disasterObjId,
  disasterLocationObjId: state.disasterLocation.disasterLocationObjId,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
})

export default connect(mapStateToProps)(DisasterClaimFormWrapper)