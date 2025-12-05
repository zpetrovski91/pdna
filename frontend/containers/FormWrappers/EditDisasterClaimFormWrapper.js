import { React, PropTypes, ComponentManager, DependencyDropdown, ExportableGrid, Modal, elements, connect } from 'perun-core'
const { alertUser } = elements
// import { SearchModal } from '../'
import { disableEvents } from '../../helpers/utils'
import { getLocationDependencyDropdownProps } from '../../helpers/location'
import { getMainLabel } from '../../helpers/labels'
import { selectedRowStyle } from '../../config/config'
import ModalLocationWrapper from './ModalLocationWrapper'
class EditDisasterClaimFormWrapper extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      gridType: 'DISASTER',
      locationInputId: 'root_LOCATION',
      disasterNameInputId: 'root_DISASTER_NAME',
      locationModal: undefined,
      disasterSearchModal: undefined,
      tableName: 'DISASTER_CLAIM'
    }
  }

  componentDidMount() {
    this.displayLocationSelectionModal(this.state.locationInputId)
    this.transformDisasterNameInput(this.state.disasterNameInputId)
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
    const titleLabel = getMainLabel('click_to_search_for_a_disaster_type', this.context)
    if (disasterNameInput) {
      disasterNameInput.style.cursor = 'pointer'
      disasterNameInput.title = titleLabel
      disasterNameInput.onclick = this.displayDisasterSearchModal
      disableEvents(disasterNameInput)
    }
  }

  displayLocationSelectionModal = () => {

    this.setState({
      locationModal: <ModalLocationWrapper tableName={this.state.tableName} formid={this.props.formid} formInstance={this.props.formInstance} />
    })
  }


  closeLocationSelectionModal = () => this.setState({ locationModal: undefined })

  selectLocation = () => {
    const chooseAtLeastARegionLabel = getMainLabel('choose_at_least_a_region', this.context)
    let selectedLocation = ''
    let selectedLocationName = ''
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
        }
        if (municInput && municInput.value && !communInput.value && !villageInput.value) {
          const selectedIndex = municInput.selectedIndex
          selectedLocation = municInput.options[selectedIndex].id
          selectedLocationName = municInput.options[selectedIndex].text
        }
        if (communInput && communInput.value && !villageInput.value) {
          const selectedIndex = communInput.selectedIndex
          selectedLocation = communInput.options[selectedIndex].id
          selectedLocationName = communInput.options[selectedIndex].text
        }
        if (villageInput && villageInput.value) {
          const selectedIndex = villageInput.selectedIndex
          selectedLocation = villageInput.options[selectedIndex].id
          selectedLocationName = villageInput.options[selectedIndex].text
        }
      }

      if (selectedLocation) {
        this.writeLocation(selectedLocation, selectedLocationName)
      }
    }
  }

  writeLocation = (selectedLocation, selectedLocationName) => {
    const { formid } = this.props
    const { locationInputId } = this.state
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      formData.LOCATION_OBJ_ID = Number(selectedLocation)
      formData.LOCATION = selectedLocationName
    }
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    this.props.formInstance.setState({ formTableData: formData })

    const locationInput = document.getElementById(locationInputId)
    if (locationInput) {
      locationInput.value = selectedLocationName
    }

    this.closeLocationSelectionModal()
  }

  displayDisasterSearchModal = () => {
    const { formid, session, locationObjId } = this.props
    const { gridType } = this.state
    const modalTitle = getMainLabel(`find_existing_${gridType.toLowerCase()}`, this.context)
    const formData = ComponentManager.getStateForComponent(formid, 'formTableData')

    const gridId = 'DISASTER_SEARCH_GRID'
    const gridConfig = `/ReactElements/getTableFieldList/${session}/DISASTER`
    const gridData = `/WsPdna/getAvailableDisasters/${session}/${locationObjId || formData.LOCATION_OBJ_ID || 0}`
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
    //   disasterSearchModal: <SearchModal gridType={gridType} onRowClick={this.onRowClick} modalTitle={modalTitle} closeModal={this.closeDisasterSearchModal} />
    // })
  }

  onRowClick = (id, idx, row) => {
    const disasterNameInput = document.getElementById(this.state.disasterNameInputId)
    if (disasterNameInput) {
      disasterNameInput.value = row['DISASTER.NAME']
    }

    let formData = ComponentManager.getStateForComponent('DISASTER_CLAIM_FORM', 'formTableData')
    if (formData) {
      formData.DISASTER_ID = row['DISASTER.OBJECT_ID']
      formData.DISASTER_NAME = row['DISASTER.NAME']
    }
    ComponentManager.setStateForComponent('DISASTER_CLAIM_FORM', 'formTableData', formData)
    this.closeDisasterSearchModal()
  }

  closeDisasterSearchModal = () => {
    this.setState({ disasterSearchModal: undefined })
    ComponentManager.cleanComponentReducerState('DISASTER_SEARCH_GRID')
  }

  render() {
    return <>
      {this.state.locationModal}
      {this.state.disasterSearchModal}
      {this.props.children}
    </>
  }
}

EditDisasterClaimFormWrapper.contextTypes = {
  intl: PropTypes.object.isRequired
}

EditDisasterClaimFormWrapper.propTypes = {
  session: PropTypes.string,
  children: PropTypes.node,
  formid: PropTypes.string,
  formInstance: PropTypes.object,
  rootLocation: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  rootLocation: state.rootLocation.location,
  locationObjId: state.additionalDependentDropdownData.additionalData,
})

export default connect(mapStateToProps)(EditDisasterClaimFormWrapper)
