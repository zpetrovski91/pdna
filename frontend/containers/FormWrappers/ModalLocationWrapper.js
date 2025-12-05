import { React, PropTypes, ComponentManager, elements, connect, axios, Loading, redux } from 'perun-core'
const { ReactBootstrap, Dropdown, alertUser } = elements
const { Modal } = ReactBootstrap
import { disableEvents } from '../../helpers/utils'
import { getMainLabel } from '../../helpers/labels'
const { useEffect, useState } = React
const { store } = redux

const ModalLocationWrapper = (props, context) => {
  const [inputId, _setId] = useState(props.locationInputId || 'root_LOCATION');
  const [show, setShow] = useState(false)
  const [lastCodeValue, setLastCodeValue] = useState(undefined)
  const [loading, setLoading] = useState(false)
  const [claimTarget, setClaimTarget] = useState('')
  const disasterObjId = props.selectedGridRows?.[0]?.['DISASTER.LOCATION_OBJ_ID'];

  // DROPDOWN OPTIONS
  const [dropdownOptions1, setDropdownOptions1] = useState(undefined)
  const [dropdownOptions2, setDropdownOptions2] = useState(undefined)
  const [dropdownOptions3, setDropdownOptions3] = useState(undefined)
  const [dropdownOptions4, setDropdownOptions4] = useState(undefined)
  useEffect(() => {
    transformInput()
  }, [props.disasterLocationObjId, disasterObjId])
  const transformInput = () => {
    const locationInput = document.getElementById(inputId)
    if (locationInput) {
      locationInput.style.cursor = 'pointer'
      locationInput.setAttribute('placeholder', `${getMainLabel('search_for_a_location', context)}`)
      locationInput.title = getMainLabel('search_for_a_location', context)
      locationInput.onclick = showModal
      disableEvents(locationInput)
    }
  }
  const showModal = () => {
    setShow(true)
    getLevelData()
  }
  const setupInitialData = (value, level, resData) => {
    setLoading(true)
    let url = ''
    const locationObjId = props.claimLocationObjId || props.disasterLocationObjId || disasterObjId;
    if (locationObjId) {
      url = `${window.server}/WsPdna/getDependentDropDownAssetCLaim/${props.session}/${value}/${locationObjId}`
    }
    else {
      url = `${window.server}/WsPdna/getDependentDropdownOrgUnits/${props.session}/${value}`
    }

    axios.get(url).then(res => {
      switch (level) {
        case 1: {
          setDropdownOptions1(processData(res.data.data.items, resData && Object.values(resData)[level]))
        }
          break;
        case 2: {
          setDropdownOptions2(processData(res.data.data.items, resData && Object.values(resData)[level]))
        }
          break;
        case 3: {
          setDropdownOptions3(processData(res.data.data.items, resData && Object.values(resData)[level]))
        }
          break;
        case 4: {
          setDropdownOptions4(processData(res.data.data.items, resData && Object.values(resData)[level]))
        }
          break;
        case 5: {
        }
          break;
      }
      setLoading(false)
    }).catch(err => {
      setLoading(false)
      console.error(err)
      const title = err.response?.data?.title || err
      const msg = err.response?.data?.message || ''
      alertUser(true, 'error', title, msg)
    })
  }
  const processData = (data, selected) => {
    let tempArr = []
    if (!selected) {
      tempArr.push({ text: "Select", value: 0, disabled: true, selected: true })
    }
    if (data) {
      data.map(dat => {
        if (dat['CODE_VALUE'] === selected) {
          tempArr.push({ text: dat['LBL_TRANSL'], value: dat['CODE_VALUE'], disabled: false, selected: true })
        } else {
          tempArr.push({ text: dat['LBL_TRANSL'], value: dat['CODE_VALUE'], disabled: false, selected: false })
        }
      })
    }
    return tempArr
  }
  const getLevelData = () => {
    let formData = ComponentManager.getStateForComponent(props.formid, 'formTableData')
    let locationId;
    if (props.locationInputId === 'root_E_LOCATION') {
      locationId = formData?.E_LOCATION_OBJ_ID || formData?.asset_claim_location_info?.E_LOCATION_OBJ_ID;
    } else {
      locationId = formData?.LOCATION_OBJ_ID || formData?.asset_claim_location_info?.LOCATION_OBJ_ID;
    }

    if (locationId) {
      setLoading(true)
      axios
        .get(`${window.server}/WsPdna/getLocationLevels/${props.session}/${locationId}`)
        .then((res) => {
          const lastValue = Object.values(res.data.data).pop();
          setLastCodeValue(lastValue)
          Object.entries(res.data.data).map(([key, value], i) => (
            setupInitialData(value, i + 1, res.data.data)
          ))
          setLoading(false)
        })
        .catch(err => {
          setLoading(false)
          console.error(err)
          const title = err.response?.data?.title || err
          const msg = err.response?.data?.message || ''
          alertUser(true, 'error', title, msg)
        })
    } else {
      setupInitialData('02', 1, null)
    }
  }
  const onChange = (e, level) => {
    switch (level) {
      case '1': {
        setDropdownOptions3(undefined)
        setDropdownOptions4(undefined)
        setupInitialData(e.target.value, Number(level) + 1, null)
        if (props.locationInputId != 'root_E_LOCATION') {
          setClaimTarget('3')
        }

      }
        break;
      case '2': {
        setDropdownOptions4(undefined)
        setupInitialData(e.target.value, Number(level) + 1, null)
        if (props.locationInputId != 'root_E_LOCATION') {
          setClaimTarget('4')
        }

      }
        break;
      case '3': {
        setupInitialData(e.target.value, Number(level) + 1, null)
        if (props.locationInputId != 'root_E_LOCATION') {
          setClaimTarget('5')
        }

      }
        break;
      case '4': {
        setupInitialData(e.target.value, Number(level) + 1, null)
        if (props.locationInputId != 'root_E_LOCATION') {
          setClaimTarget('6')
        }

      }
        break;

    }
    setLastCodeValue(e.target.value)
    if (props.locationInputId != 'root_CUSTOM_LOCATION') {
      store.dispatch({ type: 'GOT_LAST_CODE_VALUE', payload: e.target.value })
    }
  }
  const getLocationInfo = () => {
    setLoading(true)
    const url = `${window.server}/WsPdna/getTranslatedLocations/${props.session}/${lastCodeValue}`
    axios.get(url).then(res => {
      let formData = ComponentManager.getStateForComponent(props.formid, 'formTableData')
      if (props.tableName === "DISASTER_CLAIM" && claimTarget) {
        formData["TARGET"] = claimTarget;
      }
      if (props.locationInputId === 'root_DC_LOCATION') {
        formData["DC_LOCATION"] = res.data.data["FULL_LOCATION"]
        formData["DC_LOCATION_OBJ_ID"] = res.data.data["LAST_LOCATION_OBJECT_ID"]
      }
      else if (props.locationInputId === 'root_E_LOCATION') {
        formData["E_LOCATION"] = res.data.data["FULL_LOCATION"]
        formData["E_LOCATION_OBJ_ID"] = res.data.data["LAST_LOCATION_OBJECT_ID"]
      }
      else {
        formData["LOCATION"] = res.data.data["FULL_LOCATION"]
        formData["LOCATION_OBJ_ID"] = res.data.data["LAST_LOCATION_OBJECT_ID"]
      }
      ComponentManager.setStateForComponent(props.formId, 'formTableData', formData)
      props.formInstance.setState({ formTableData: formData })
      document.getElementById(inputId).value = res.data.data["FULL_LOCATION"]
      props.formInstance.onInputChange(formData)
      setLoading(false)
      setShow(false)
      setDropdownOptions1(undefined)
      setDropdownOptions2(undefined)
      setDropdownOptions3(undefined)
      setDropdownOptions4(undefined)
      setLastCodeValue(undefined)
    }).catch(err => {
      setLoading(false)
      console.error(err)
      const title = err.response?.data?.title || err
      const msg = err.response?.data?.message || ''
      alertUser(true, 'error', title, msg)
    })
  }
  return (
    <>
      {loading && <Loading />}
      {props.children}
      {show && (
        <Modal className='pdna-modal pdna-entitylanguage-modal' show={show} onHide={() => {
          setShow(false)
          setDropdownOptions1(undefined)
          setDropdownOptions2(undefined)
          setDropdownOptions3(undefined)
          setDropdownOptions4(undefined)
          setLastCodeValue(undefined)
        }}>
          <Modal.Header className='pdna-modal-header' closeButton>
            <Modal.Title>{getMainLabel('disaster_claim.location', context)}</Modal.Title>
          </Modal.Header>
          <Modal.Body className='pdna-modal-body pdna-entitylanguage-modal-body'>
            <div className={'pdna-entitylanguage-modal-con'}>
              <Dropdown
                key={`dropdown_0`}
                id={`dropdown_0`}
                name={`dropdown_0`}
                options={[{ text: props.rootLocation?.labelCode, value: props.rootLocation?.value, disabled: true, selected: true }]}
                style={{ marginLeft: '0.5rem' }}
              />
              {dropdownOptions1 && <Dropdown
                key={`dropdown_1`}
                id={`dropdown_1`}
                name={`dropdown_1`}
                onChange={(e) => onChange(e, '1')}
                options={dropdownOptions1}
                style={{ marginLeft: '0.5rem' }}
              />}
              {dropdownOptions2 && dropdownOptions2 && <Dropdown
                key={`dropdown_2`}
                id={`dropdown_2`}
                name={`dropdown_2`}
                onChange={(e) => onChange(e, '2')}
                options={dropdownOptions2}
                style={{ marginLeft: '0.5rem' }}
              />}
              {dropdownOptions3 && dropdownOptions3 && <Dropdown
                key={`dropdown_3`}
                id={`dropdown_3`}
                name={`dropdown_3`}
                onChange={(e) => onChange(e, '3')}
                options={dropdownOptions3}
                style={{ marginLeft: '0.5rem' }}
              />}
              {dropdownOptions4 && dropdownOptions4 && <Dropdown
                key={`dropdown_4`}
                id={`dropdown_4`}
                name={`dropdown_4`}
                onChange={(e) => onChange(e, '4')}
                options={dropdownOptions4}
                style={{ marginLeft: '0.5rem' }}
              />}
            </div >
            <div className='pdna-entitylanguage-modal-btn'>
              <button type="button" className="btn-success btn_save_form" onClick={() => getLocationInfo()}>{getMainLabel('select_the_location', context)}</button>
            </div>
          </Modal.Body>
          <Modal.Footer className='pdna-modal-footer' />
        </Modal>
      )}
    </>
  )
}
ModalLocationWrapper.contextTypes = {
  intl: PropTypes.object.isRequired
}

ModalLocationWrapper.propTypes = {
  session: PropTypes.string,
  locationObjId: PropTypes.string,
  rootLocation: PropTypes.object,
  formid: PropTypes.string,
  children: PropTypes.node,
}

const mapStateToProps = (state) => ({
  session: state.security.svSession,
  locationObjId: state.additionalDependentDropdownData.additionalData,
  rootLocation: state.rootLocation.location,
  disasterLocationObjId: state.disasterLocation.disasterLocationObjId,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
  lastCodeValue: state.lastCodeValue.lastCodeValue
})
export default connect(mapStateToProps)(ModalLocationWrapper)