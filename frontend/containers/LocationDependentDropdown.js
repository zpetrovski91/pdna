import { React, PropTypes, ComponentManager, Loading, axios, elements, connect } from 'perun-core'
const { Dropdown, alertUser } = elements
import { flattenObject, isValidArray, jsonToURI, strcmp } from '../helpers/utils'
import { getMainLabel } from '../helpers/labels'

class LocationDependentDropdown extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      tableName: 'ASSET_CLAIM',
      locationInputId: 'root_asset_claim_location_info_LOCATION',
      initialDropdown: undefined,
      firstDependentDropdown: undefined,
      secondDependentDropdown: undefined,
      thirdDependentDropdown: undefined,
      selectedLocationName: undefined,
      selectedLocationObjId: undefined,
      selectedLocationLevel: undefined,
      existingLocation: [],
      fullSelectedLocationName: []
    }
  }

  componentDidMount() {
    const { shouldPrepopulate, formData } = this.props
    this.getInitialDropdownData(shouldPrepopulate)
    if (shouldPrepopulate && formData) {
      const flattenedFormData = flattenObject(formData)
      // Split the existing location string by comma & trim any whitespaces
      const existingLocation = flattenedFormData?.LOCATION?.split(',').map(v => v.trim())
      const fullSelectedLocationName = existingLocation?.slice()
      this.setState({ existingLocation, fullSelectedLocationName })
    }
  }

  getInitialDropdownData = shouldPrepopulate => {
    this.setState({ loading: true })
    const { session, claimLocationObjId } = this.props
    const { tableName } = this.state
    const verbPath = `WsPdna/getDependentDropdownCustom/${session}/${tableName}/0`
    const url = `${window.server}/${verbPath}`
    const data = jsonToURI({ parentLocationId: claimLocationObjId })
    const reqConfig = { method: 'post', data, url }
    axios(reqConfig).then(res => {
      this.setState({ loading: false })
      const label = getMainLabel('choose_a_state', this.context)
      const initialLocation = [{ text: label, value: 0, disabled: true, selected: true }]
      if (res.data?.data && isValidArray(res.data?.data, 1)) {
        res.data.data.forEach(location => {
          const translatedValue = location.TRANSLATED_VALUE
          const locationCode = location.LOCATION_CODE
          const locationObjId = location.object_id
          const locationLevel = location.LEVEL
          const selectedRootLocation = {
            text: translatedValue, value: `${locationCode}_${locationObjId}_${locationLevel}_${translatedValue}`, disabled: true, selected: true
          }
          initialLocation.push(selectedRootLocation)
        })
        this.generateInitialDropdown(initialLocation, shouldPrepopulate)
      }
    }).catch(err => {
      this.setState({ loading: false })
      console.error(err)
      const title = err.response?.data?.title || err
      const msg = err.response?.data?.message || ''
      alertUser(true, 'error', title, msg)
    })
  }

  generateInitialDropdown = (initialLocation, shouldPrepopulate) => {
    const initialDropdown = <Dropdown key='Region' id='Region' name='Region' disabled onChange={this.onChange} options={initialLocation} />
    this.setState({ initialDropdown })
    this.onChange(false, initialLocation[1], shouldPrepopulate)
  }

  onChange = (e, selectedVal, shouldPrepopulate) => {
    if (selectedVal) {
      this.setState({
        selectedLocationObjId: selectedVal.value.split('_')[1],
        selectedLocationName: selectedVal.value.split('_')[3],
        selectedLocationLevel: Number(selectedVal.value.split('_')[2]) + 1
      })
      if (!shouldPrepopulate) {
        this.setState({ fullSelectedLocationName: [selectedVal.value.split('_')[3]] })
      }
      this.getDependentDropdownData(selectedVal.value.split('_')[0], Number(selectedVal.value.split('_')[2]) + 1, shouldPrepopulate)
    } else {
      const { fullSelectedLocationName } = this.state
      const fullSelectedLocationNameArr = fullSelectedLocationName
      const currentLocationLevel = Number(e.target.value.split('_')[2])
      switch (currentLocationLevel) {
        case 2:
          // Replace the second element & remove everything after it
          fullSelectedLocationNameArr?.splice(1, 3, e.target.value.split('_')[3])
          break
        case 3:
          // Replace the third element & remove everything after it
          fullSelectedLocationNameArr?.splice(2, 2, e.target.value.split('_')[3])
          break
        case 4:
          // Replace the fourth element
          fullSelectedLocationNameArr?.splice(3, 1, e.target.value.split('_')[3])
          break
        default:
          break
      }

      this.setState({
        selectedLocationObjId: e.target.value.split('_')[1],
        selectedLocationName: e.target.value.split('_')[3],
        selectedLocationLevel: Number(e.target.value.split('_')[2]) + 1,
        fullSelectedLocationName: fullSelectedLocationNameArr
      })
      this.getDependentDropdownData(e.target.value.split('_')[0], Number(e.target.value.split('_')[2]) + 1)
    }
  }

  getDependentDropdownData = (value, level, shouldPrepopulate) => {
    const { session, claimLocationObjId } = this.props
    const { tableName, existingLocation } = this.state
    let name = ''
    switch (level) {
      case 2: name = 'municipality'
        break
      case 3: name = 'community'
        break
      case 4: name = 'village'
        break
      default: name = ''
        break
    }
    if (level > 4) {
      return false
    } else {
      this.setState({ loading: true })
      const verbPath = `WsPdna/getDependentDropdownCustom/${session}/${tableName}/${value}`
      const url = `${window.server}/${verbPath}`
      const data = jsonToURI({ parentLocationId: claimLocationObjId })
      const reqConfig = { method: 'post', data, url }
      axios(reqConfig).then(res => {
        this.setState({ loading: false })
        const label = getMainLabel(`choose_a_${name}`, this.context)
        const dependentLocation = [{ text: label, value: 0, disabled: true, selected: true }]
        let locationToSelect = null
        if (res.data?.data && isValidArray(res.data.data, 1)) {
          res.data.data.forEach(location => {
            const translatedValue = location.TRANSLATED_VALUE
            const locationCode = location.LOCATION_CODE
            const locationObjId = location.object_id
            const locationLevel = location.LEVEL
            let selected = false
            if (shouldPrepopulate && isValidArray(existingLocation, 1)) {
              if (strcmp(translatedValue?.trim(), existingLocation[level - 1]?.trim())) {
                selected = true
                locationToSelect = { value: `${locationCode}_${locationObjId}_${locationLevel}_${translatedValue}` }
              }
            }
            dependentLocation.push({ text: translatedValue, value: `${locationCode}_${locationObjId}_${locationLevel}_${translatedValue}`, selected })
          })
          if (level === 2) {
            this.generateFirstDependentDropdown(dependentLocation, name, locationToSelect)
          } else if (level === 3) {
            this.generateSecondDependentDropdown(dependentLocation, name, locationToSelect)
          } else if (level === 4) {
            this.generateThirdDependentDropdown(dependentLocation, name, locationToSelect)
          }
        }
      }).catch(err => {
        this.setState({ loading: false })
        console.error(err)
        const title = err.response?.data?.title || err
        const msg = err.response?.data?.message || ''
        alertUser(true, 'error', title, msg)
      })
    }
  }

  generateFirstDependentDropdown = (dependentLocation, name, locationToSelect) => {
    const firstDependentDropdown = <Dropdown key={name} id={name} name={name} onChange={this.onChange} options={dependentLocation} style={{ marginLeft: '0.5rem' }} />
    this.setState({ firstDependentDropdown, secondDependentDropdown: undefined, thirdDependentDropdown: undefined })
    if (locationToSelect) {
      this.onChange(false, locationToSelect, true)
    }
  }

  generateSecondDependentDropdown = (dependentLocation, name, locationToSelect) => {
    const secondDependentDropdown = <Dropdown key={name} id={name} name={name} onChange={this.onChange} options={dependentLocation} style={{ marginLeft: '0.5rem' }} />
    this.setState({ secondDependentDropdown: undefined }, () => this.setState({ secondDependentDropdown, thirdDependentDropdown: undefined }))
    if (locationToSelect) {
      this.onChange(false, locationToSelect, true)
    }
  }

  generateThirdDependentDropdown = (dependentLocation, name, locationToSelect) => {
    const thirdDependentDropdown = <Dropdown key={name} id={name} name={name} onChange={this.onChange} options={dependentLocation} style={{ marginLeft: '0.5rem' }} />
    this.setState({ thirdDependentDropdown: undefined }, () => this.setState({ thirdDependentDropdown }))
    if (locationToSelect) {
      this.onChange(false, locationToSelect, true)
    }
  }

  selectLocation = () => {
    const { formId, formInstance } = this.props
    const { selectedLocationObjId, selectedLocationLevel, locationInputId, fullSelectedLocationName } = this.state
    if (!selectedLocationLevel || selectedLocationLevel <= 4) {
      alertUser(true, 'info', getMainLabel('choose_a_next_location_level', this.context))
    } else {
      const locationInput = document.getElementById(locationInputId)
      const selectedLocationName = fullSelectedLocationName.join(', ')
      if (locationInput) {
        locationInput.value = selectedLocationName
      }
      let formData = ComponentManager.getStateForComponent(formId, 'formTableData')
      if (formData) {
        formData.LOCATION_OBJ_ID = Number(selectedLocationObjId)
        formData.LOCATION = selectedLocationName
        if (!formData.asset_claim_location_info) {
          formData.asset_claim_location_info = {}
          formData.asset_claim_location_info.LOCATION = selectedLocationName
        } else {
          formData.asset_claim_location_info.LOCATION = selectedLocationName
        }
      }
      ComponentManager.setStateForComponent(formId, 'formTableData', formData)
      formInstance.setState({ formTableData: formData })
      this.props.closeModal()
    }
  }
  fixHtmlValue = () => {
    const { formId } = this.props
    const data = ComponentManager.getStateForComponent(formId, 'formTableData')
    if (data['LOCATION']) {
      document.getElementById("root_asset_claim_location_info_LOCATION").required = false
      document.getElementById("root_asset_claim_location_info_LOCATION").value = data['LOCATION']
    }

  }

  render() {
    const { loading, initialDropdown, firstDependentDropdown, secondDependentDropdown, thirdDependentDropdown } = this.state
    return (
      <React.Fragment>
        {loading && <Loading />}
        <div className='d-flex flex-row justify-content-center align-items-center'>
          {initialDropdown}
          {firstDependentDropdown}
          {secondDependentDropdown}
          {thirdDependentDropdown}
        </div>
        <div className='h6 text-center mt-2 mb-n2 btn_location'>
          <button type='button' id='select-location' className='btn-success btn_save_form w-auto' onClick={() => { this.selectLocation(), this.fixHtmlValue() }}>
            {getMainLabel('select_the_location', this.context)}
          </button>
        </div>
      </React.Fragment>
    )
  }
}

LocationDependentDropdown.contextTypes = {
  intl: PropTypes.object.isRequired
}

LocationDependentDropdown.propTypes = {
  session: PropTypes.string,
  claimLocationObjId: PropTypes.number,
  closeModal: PropTypes.func,
  formId: PropTypes.string,
  shouldPrepopulate: PropTypes.bool,
  formData: PropTypes.object,
  formInstance: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  claimLocationObjId: state.selectedClaim.locationObjId
})

export default connect(mapStateToProps)(LocationDependentDropdown)
