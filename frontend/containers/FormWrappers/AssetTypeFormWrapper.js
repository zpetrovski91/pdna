import { React, PropTypes, ComponentManager, redux, connect, elements, Modal, axios } from 'perun-core'
const { alertUser, ReactBootstrap } = elements
const { store } = redux
import { SearchModal, LocationDependentDropdown } from '../'
import { disableEvents, flattenObject, isValidArray, strcmp } from '../../helpers/utils'
import { getMainLabel } from '../../helpers/labels'
import MapContainer from '../../components/Map/CaseMap'
const { Modal: MapModal } = ReactBootstrap;
import { getTableLabel } from '../../helpers/labels'
import PolygonMap from '../../components/Map/PolygonMap'
import { handleErrorResponse } from '../../helpers/handleErrorResponse'
import ModalLocationWrapper from './ModalLocationWrapper'
class AssetTypeFormWrapper extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      gridType: 'ASSET_TYPE',
      inputId: 'root_damaged_destroyed_units_COMMODITY_OR_ASSET',
      unitInputId: 'root_damaged_destroyed_units_UNIT',
      locationInputId: 'root_asset_claim_location_info_LOCATION',
      latitudeInputId: 'root_asset_claim_location_info_LATITUDE',
      longitudeInputId: 'root_asset_claim_location_info_LONGITUDE',
      damagedInputId: 'root_damaged_destroyed_units_DAMAGED_UNITS',
      destroyedInputId: 'root_damaged_destroyed_units_DESTROYED_UNITS',
      assetTypeSearchModal: undefined,
      locationSearchModal: undefined,
      mapModal: undefined,
      polygonModal: undefined,
      show: false,
      polygonModalShow: false,
      promptShown: false,
      promptDamageShow: false,
      subsectorType: '',
      unitInputType: '',
      closeMap: '',
      assetType: ''
    }

  }

  componentDidMount() {

    const { formid } = this.props
    let statusClaim = ComponentManager.getStateForComponent(formid, 'claimStatus')
    if (ComponentManager.getStateForComponent(formid, 'closeMap')) {
      let map = ComponentManager.getStateForComponent(formid, 'closeMap')
      this.setState({ closeMap: map });
    }
    const { inputId, locationInputId, latitudeInputId, longitudeInputId, damagedInputId, destroyedInputId } = this.state
    this.transformJsonSchema(formid)
    this.transformCommodityOrAssetInput(inputId)
    this.displayLocationSearchModal(locationInputId)
    this.aquaAssetClaimFields();
    if (statusClaim === 'draft') {
      this.transformCoordinates(latitudeInputId, longitudeInputId)
      this.transformInput(damagedInputId, 'damaged');
      this.transformInput(destroyedInputId, 'destroyed');
    }
  }

  UNSAFE_componentWillReceiveProps(nextProps) {
    if ((this.props.secondaryModalIsActive !== nextProps.secondaryModalIsActive) && nextProps.secondaryModalIsActive) {
      store.dispatch({ type: 'SHOULD_SEARCH_MODAL_CLOSE_ON_ESC', payload: false })
    } else if ((this.props.secondaryModalIsActive !== nextProps.secondaryModalIsActive) && !nextProps.secondaryModalIsActive) {
      store.dispatch({ type: 'SHOULD_SEARCH_MODAL_CLOSE_ON_ESC', payload: true })
    }
  }

  transformJsonSchema = formId => {
    const jsonSchema = ComponentManager.getStateForComponent(formId, 'formData')
    if (jsonSchema) {
      const requiredFieldsArr = jsonSchema?.required
      if (isValidArray(requiredFieldsArr, 1)) {
        // This will remove the unneeded fields from the top-level required fields array
        const newRequiredFieldsArr = requiredFieldsArr.filter(el => !strcmp(el, 'LOCATION') && !strcmp(el, 'CADASTRAL_PARCEL'))
        jsonSchema.required = newRequiredFieldsArr
        ComponentManager.setStateForComponent(formId, null, { formData: jsonSchema })
      }
    }
  }

  transformCommodityOrAssetInput = inputId => {
    const commodityOrAssetInput = document.getElementById(inputId)
    if (commodityOrAssetInput) {
      commodityOrAssetInput.onclick = this.displayAssetTypeSearchModal
      commodityOrAssetInput.setAttribute('required', '')
      commodityOrAssetInput.style.cursor = 'pointer'
      commodityOrAssetInput.setAttribute('placeholder', getMainLabel('search', this.context))
      disableEvents(commodityOrAssetInput)
    }
  }

  displayAssetTypeSearchModal = () => {
    const { gridType } = this.state
    const modalTitle = getMainLabel(`find_existing_${gridType.toLowerCase()}`, this.context)

    this.setState({
      assetTypeSearchModal: <SearchModal gridType={gridType} onRowClick={this.onRowClick} modalTitle={modalTitle} closeModal={this.closeAssetTypeSearchModal} />
    })
  }

  onRowClick = (_id, _idx, row) => {
    const { formid, formInstance } = this.props
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    const damagedUnitsInput = document.getElementById('root_damaged_destroyed_units_DAMAGED_UNITS')
    const damagedUnitsLabel = document.querySelectorAll('[for="root_damaged_destroyed_units_DAMAGED_UNITS"]')[0]
    const destroyedUnitsInput = document.getElementById('root_damaged_destroyed_units_DESTROYED_UNITS')
    const destroyedUnitsLabel = document.querySelectorAll('[for="root_damaged_destroyed_units_DESTROYED_UNITS"]')[0]
    const unitsBeforeInput = document.getElementById('root_UNITS_BEFORE')
    const unitsBeforeLabel = document.querySelectorAll('[for="root_UNITS_BEFORE"]')[0]
    const subsector = row['ASSET_TYPE.SUBSECTOR']
    this.setState({ subsectorType: subsector })
    // Check if the selected subsector is Fishery
    if (subsector === '4') {
      // Hide some fields if it is
      if (damagedUnitsInput && damagedUnitsLabel) {
        damagedUnitsInput.style.display = 'none'
        damagedUnitsInput.value = ''
        damagedUnitsLabel.style.display = 'none'
      }
      if (destroyedUnitsInput && destroyedUnitsLabel) {
        destroyedUnitsInput.style.display = 'none'
        destroyedUnitsInput.value = ''
        destroyedUnitsLabel.style.display = 'none'
      }
      if (unitsBeforeInput && unitsBeforeLabel) {
        unitsBeforeInput.style.display = 'none'
        unitsBeforeLabel.style.display = 'none'
      }
      // Reset the form data
      formData['damaged_destroyed_units'].DAMAGED_UNITS = undefined
      formData['damaged_destroyed_units'].DESTROYED_UNITS = undefined
      formData.UNITS_BEFORE = undefined
      ComponentManager.setStateForComponent(formid, 'formTableData', formData)
      formInstance.setState({ formTableData: formData })
    } else {
      // Display the fields if it isn't
      if (damagedUnitsInput && damagedUnitsLabel) {
        damagedUnitsInput.style.display = 'block'
        damagedUnitsLabel.style.display = 'block'
      }
      if (destroyedUnitsInput && destroyedUnitsLabel) {
        destroyedUnitsInput.style.display = 'block'
        destroyedUnitsLabel.style.display = 'block'
      }
      if (unitsBeforeInput && unitsBeforeLabel) {
        unitsBeforeInput.style.display = 'block'
        unitsBeforeLabel.style.display = 'block'
      }
    }
    const commodityOrAssetInput = document.getElementById(this.state.inputId)
    if (commodityOrAssetInput) {
      commodityOrAssetInput.value = row['ASSET_TYPE.ASSET_NAME']
    }
    const unit = document.getElementById(this.state.inputId)
    if (unit) {
      const assetType = row['ASSET_TYPE.TYPE'];
      if (subsector === '5') {
        this.aquaAssetClaimFields(assetType, subsector);
      }
      else {
        this.aquaAssetClaimFields(assetType);
      }

    }
    const unitInput = document.getElementById(this.state.unitInputId);
    if (unitInput) {
      this.setState({ unitInputType: unitInput.value = row['ASSET_TYPE.UNIT'] })

    }

    if (formData) {
      formData.ASSET_TYPE_ID = row['ASSET_TYPE.OBJECT_ID']
      if (!formData.damaged_destroyed_units) {
        formData.damaged_destroyed_units = {}
      }
      formData.damaged_destroyed_units.COMMODITY_OR_ASSET = row['ASSET_TYPE.ASSET_NAME']
      formData.damaged_destroyed_units.UNIT = row['ASSET_TYPE.UNIT']
    }
    ComponentManager.setStateForComponent(formid, 'formTableData', formData)
    formInstance.setState({ formTableData: formData })
    formInstance.onInputChange(formData)
    this.closeAssetTypeSearchModal()
  }
  aquaAssetClaimFields = (type, subsector) => {
    const { formid, formInstance } = this.props;
    const assetType = ComponentManager.getStateForComponent(formid, 'assetType');
    const verbPath = `ReactElements/getRowDataByObjectId/${this.props.session}/${assetType}/ASSET_TYPE`;
    const url = `${window.server}/${verbPath}`;
    let disableDamaged = false;
    let disableDestroyed = false;
    const damagedTypes = ['131', '221', '321', '421', '521', '132', '222', '322', '422', '522', '314', '313'];
    const destroyedTypes = ['311', '312'];

    if (damagedTypes.includes(type)) {
      disableDamaged = true;
    }
    if (destroyedTypes.includes(type)) {
      disableDestroyed = true;
    }
    if (subsector) {
      disableDestroyed = true;
    }
    if (assetType) {
      axios.get(url)
        .then(res => {
          if (res) {
            const assetTypeValue = res.data[0]['ASSET_TYPE.TYPE'];
            disableDamaged = ['131', '221', '321', '421', '521', '132', '222', '322', '422', '522', '314', '313'].includes(assetTypeValue);
            disableDestroyed = ['311', '312'].includes(assetTypeValue);
          }
          this.updateUiSchema(formid, formInstance, disableDamaged, disableDestroyed, false); //for EXISTING CLAIMS don't update JSONSchema
          ComponentManager.setStateForComponent(formid, 'assetType', null)
        })
        .catch(err => {
          const { response } = err;
          handleErrorResponse(response, this.context);
        });
    }
    else {
      this.updateUiSchema(formid, formInstance, disableDamaged, disableDestroyed);
    }
  }
  updateUiSchema = (formid, formInstance, disableDamaged, disableDestroyed, updateJson) => {
    const uiSchema = ComponentManager.getStateForComponent(formid, 'uischema');
    if (uiSchema) {
      if (!uiSchema['damaged_destroyed_units']) {
        uiSchema['damaged_destroyed_units'] = {};
      }
      uiSchema['damaged_destroyed_units']['DAMAGED_UNITS'] = {
        ...uiSchema['damaged_destroyed_units']['DAMAGED_UNITS'],
        'ui:disabled': disableDamaged
      };
      uiSchema['damaged_destroyed_units']['DESTROYED_UNITS'] = {
        ...uiSchema['damaged_destroyed_units']['DESTROYED_UNITS'],
        'ui:disabled': disableDestroyed
      };
      ComponentManager.setStateForComponent(formid, 'uischema', uiSchema);
      formInstance.setState({ uischema: uiSchema });

    }
    const formData = ComponentManager.getStateForComponent(formid, 'formTableData');
    if (formData) {
      formData['damaged_destroyed_units'] = formData['damaged_destroyed_units'] || {};
      formData['damaged_destroyed_units'] = {
        ...formData['damaged_destroyed_units'],
        DAMAGED_UNITS: disableDamaged ? undefined : formData['damaged_destroyed_units'].DAMAGED_UNITS,
        DESTROYED_UNITS: disableDestroyed ? undefined : formData['damaged_destroyed_units'].DESTROYED_UNITS
      };
      ComponentManager.setStateForComponent(formid, 'formTableData', formData);
      formInstance.setState({ formTableData: formData });
    }
    if (!updateJson) {
      this.updateJsonSchema(formid, disableDamaged, disableDestroyed);
    }
  }

  updateJsonSchema = (formId, disableDamaged, disableDestroyed) => {
    const jsonSchema = ComponentManager.getStateForComponent(formId, 'formData');
    if (jsonSchema) {
      const requiredFieldsArr = jsonSchema.properties.damaged_destroyed_units.required;
      let newRequiredFieldsArr = [...requiredFieldsArr];
      if (disableDamaged) {
        newRequiredFieldsArr = newRequiredFieldsArr.filter(field => field !== 'DAMAGED_UNITS');
      } else if (!requiredFieldsArr.includes('DAMAGED_UNITS')) {
        newRequiredFieldsArr.push('DAMAGED_UNITS');
      }
      if (disableDestroyed) {
        newRequiredFieldsArr = newRequiredFieldsArr.filter(field => field !== 'DESTROYED_UNITS');
      } else if (!requiredFieldsArr.includes('DESTROYED_UNITS')) {
        newRequiredFieldsArr.push('DESTROYED_UNITS');
      }
      jsonSchema.properties.damaged_destroyed_units.required = newRequiredFieldsArr;
      ComponentManager.setStateForComponent(formId, null, { formData: jsonSchema });
    }
  }

  closeAssetTypeSearchModal = () => {
    this.setState({ assetTypeSearchModal: undefined })
  }

  transformLocationInput = inputId => {
    const locationInput = document.getElementById(inputId)
    if (locationInput) {
      locationInput.onclick = this.displayLocationSearchModal
      locationInput.style.cursor = 'pointer'
      locationInput.setAttribute('placeholder', getMainLabel('search', this.context))
      disableEvents(locationInput)
    }
  }
  transformCoordinates = (lat, lng) => {
    const latitudeInput = document.getElementById(lat);
    const longitudeInput = document.getElementById(lng);

    const handleClick = () => {
      if (!this.state.promptShown) {
        this.displayPrompt();
      }
    };

    if (latitudeInput) latitudeInput.onclick = handleClick;
    if (longitudeInput) longitudeInput.onclick = handleClick;
  }

  transformInput = (inputId, type) => {
    const inputElement = document.getElementById(inputId);
    const handleClick = () => {
      const promptKey = type === 'damaged' ? 'promptDamageShow' : 'promptDestroyedShow';
      if (!this.state[promptKey]) {
        this.displayPromptUnit(type);
      }
    };

    if (inputElement) inputElement.onclick = handleClick;
  };

  displayPromptUnit = (type) => {
    const { closeMap } = this.state
    const { formid } = this.props;
    let unitType = ComponentManager.getStateForComponent(formid, 'unitType')
    const { unitInputType } = this.state
    if (unitInputType === '12' || unitInputType === '13' || unitType == '12' || unitType == '13') {
      const isDamage = type === 'damaged';
      this.setState({
        promptDamageShow: isDamage,
        promptDestroyedShow: !isDamage,
      });

      alertUser(
        true,
        'warning',
        getTableLabel('asset_claim', 'damaged_destroyed_units', this.context),
        null,
        () => { closeMap(), this.openPolygonMap(type, unitType) },
        () => { },
        true,
        getMainLabel('yes', this.context),
        getMainLabel('no', this.context)
      );
    }

  };
  displayPrompt = () => {
    this.setState({ promptShown: true });
    alertUser(true, 'warning', getTableLabel('asset_claim', 'coordinates_asset_claim', this.context), null,
      () => this.openMapModal(),
      () => { },
      true,
      getMainLabel('yes', this.context),
      getMainLabel('no', this.context)
    );
  }

  openPolygonMap = (type, unitType) => {
    const { unitInputType } = this.state
    this.setState({ polygonModalShow: true });
    const { formid, formInstance } = this.props;
    this.setState({
      polygonModal: (
        <MapModal
          className={`pdna-modal`}
          show={this.state.polygonModalShow}
          onHide={this.closePolygonModal}
        >
          <MapModal.Header className={'pdna-modal-header'} closeButton>
            <MapModal.Title> {getTableLabel('asset_claim', 'polygon', this.context)}</MapModal.Title>
          </MapModal.Header>
          <MapModal.Body className={`pdna-modal-body dal-indicators-modal-body`}>
            <PolygonMap formId={formid} formInstance={formInstance} type={type} unitType={unitType} unitInputType={unitInputType} closeModal={this.closePolygonModal} />
          </MapModal.Body>
          <MapModal.Footer className={'pdna-modal-footer'} />
        </MapModal>
      )
    });
  }

  openMapModal = () => {
    this.setState({ show: true }, () => {
      const { formid, formInstance } = this.props;
      this.setState({
        mapModal: (
          <MapModal
            className={`pdna-modal`}
            show={this.state.show}
            onHide={this.closeMapModal}
          >
            <MapModal.Header className={'pdna-modal-header'} closeButton>
              <MapModal.Title></MapModal.Title>
            </MapModal.Header>
            <MapModal.Body className={`pdna-modal-body dal-indicators-modal-body`}>
              <MapContainer formId={formid} formInstance={formInstance} closeModal={this.closeMapModal} />
            </MapModal.Body>
            <MapModal.Footer className={'pdna-modal-footer'} />
          </MapModal>
        )
      });
    });
  }
  closeMapModal = () => {
    this.setState({
      mapModal: undefined
    })
    this.setState({ show: false })
    const { formid, formInstance } = this.props
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    formInstance.setState({ formTableData: formData })
  }

  closePolygonModal = () => {
    this.setState({
      polygonModal: undefined
    })
    this.setState({ polygonModalShow: false })
    const { formid, formInstance } = this.props
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    formInstance.setState({ formTableData: formData })
  }

  displayLocationSearchModal = () => {

    this.setState({
      locationSearchModal: <ModalLocationWrapper formid={this.props.formid} tableName={this.state.tableName} locationInputId={this.state.locationInputId} formInstance={this.props.formInstance} claimLocationObjId={this.props.claimLocationObjId} />
    })
  }

  closeLocationSearchModal = () => {
    this.setState({ locationSearchModal: undefined })
  }

  render() {
    return <>
      {this.state.assetTypeSearchModal}
      {this.state.locationSearchModal}
      {this.props.children}
      {this.state.mapModal}
      {this.state.polygonModal}
    </>
  }
}

AssetTypeFormWrapper.contextTypes = {
  intl: PropTypes.object.isRequired
}

AssetTypeFormWrapper.propTypes = {
  session: PropTypes.string,
  children: PropTypes.node,
  secondaryModalIsActive: PropTypes.bool,
  formid: PropTypes.string,
  formInstance: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  secondaryModalIsActive: state.modal.secondaryModalIsActive,
  claimLocationObjId: state.selectedClaim.locationObjId,
  disasterClaimCoordinates: state.coordinates.disasterClaimCoordinates?.coordinates,
})

export default connect(mapStateToProps)(AssetTypeFormWrapper)