import {
  React, PropTypes, ComponentManager, GridManager, GenericForm, ExportableGrid, Modal, Loading,
  axios, elements, createHashHistory, redux, connect
} from 'perun-core'
const { alertUser } = elements
const { store } = redux
const hashHistory = createHashHistory()
import { BackButton, SummaryInfo } from '../Misc'
import { SearchModal, LocationGridModal } from '../../containers'
import AssetClaim from './AssetClaim'
import CalculationGrid from './Calculation/CalculationGrid'
import DALCalculationGrid from './Calculation/DALCalculationGrid'
import Questionnaires from '../Misc/Questionnaires/Questionnaires'
import { getCalculations, translateClaimTarget } from './utils'
import { EditDisasterClaimFormWrapper } from '../../containers/FormWrappers'
import { ddVerbPath, selectedRowStyle } from '../../config/config'
import getCodeValue from '../../config/codesConfig'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { getMainLabel } from '../../helpers/labels'
import { strcmp, isValidArray, handleRowSelection, flattenObject, jsonToURI, resetFormSaveState } from '../../helpers/utils'
import icons from '../../svg/icons'

class SingleClaim extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      assetClaims: undefined,
      assetTypes: undefined,
      tableName: 'DISASTER_CLAIM',
      secondaryTableName: 'ASSET_CLAIM',
      tertiaryTableName: 'ENTITY',
      quaternaryTableName: 'ASSET_CLAIM_CONTROL',
      quinaryTableName: 'VILLAGE',
      sideMenuItems: ['general', 'asset_claim', 'claim_calculation', 'dal_calculation'],
      sideMenuLabels: ['general_claim_info', 'reported_items', 'claim_calculation', 'dal_calculation'],
      sideMenuClickActions: ['form', 'assetClaim', 'calculationGrid', 'dalCalculationGrid'],
      sideMenuAdditionalInfo: ['', '', '', 'valuate'],
      sideMenuAdditionalInfoLabels: ['', '', 'valuate_asset_claim'],
      selectedSideMenuItem: '',
      assetClaim: undefined,
      questionnaires: undefined,
      form: undefined,
      grid: undefined,
      calculationGrid: undefined,
      dalCalculationGrid: undefined,
      gridSearchModal: undefined,
      locationGridModal: undefined,
      entityFormModal: undefined,
      target: '',
      summaryInfoData: undefined,
      entityInfoData: undefined,
      controlRemoveBtn: true,
      locationObjId: ''
    }
  }

  componentDidMount() {
    const { match: { params: { target } } } = this.props
    if (strcmp(target, '1')) {
      this.getEntityData()
    }
    this.translateClaimTarget()
    this.getAssetClaimsPerDisasterClaim()
    this.getClaimData()
    this.handleSideMenuClick('assetClaim', 'asset_claim', '', '')
    this.setRemove();
  }

  setRemove = (value) => {
    this.setState({ controlRemoveBtn: value })
  }

  componentDidUpdate(prevProps, prevState) {
    if (!strcmp(this.state.selectedSideMenuItem, prevState.selectedSideMenuItem)) {
      ComponentManager.cleanComponentReducerState(`${prevState.selectedSideMenuItem.toUpperCase()}_GRID`)
    }
  }

  componentWillUnmount() {
    ComponentManager.cleanComponentReducerState(`${this.state.selectedSideMenuItem.toUpperCase()}_GRID`)
    store.dispatch({ type: 'RESET_THE_ASSET_CLAIMS_WITH_TYPES' })
    store.dispatch({ type: 'RESET_THE_CALCULATIONS' })
  }

  translateClaimTarget = () => {
    this.setState({ loading: true })
    const { match, session } = this.props
    const {
      sideMenuItems: items,
      sideMenuLabels: labels,
      sideMenuClickActions: actions,
      sideMenuAdditionalInfo: additionalInfo,
      sideMenuAdditionalInfoLabels: additionalInfoLabels
    } = this.state
    const verbPath = `WsPdna/getTargetLabelValue/${session}/${match.params.target}`
    const url = `${window.server}/${verbPath}`
    translateClaimTarget(url).then(res => {
      if (res.data) {
        this.setState({ target: res.data })
        actions.splice(1, 0, 'grid')
        switch (res.data) {
          case 'single entity':
            items.splice(1, 0, 'entity')
            labels.splice(1, 0, 'entity')
            additionalInfo.splice(1, 0, 'linkAndRegister')
            additionalInfoLabels.splice(1, 0, 'find_existing_entity')
            break;
          case 'multiple entity':
            items.splice(1, 0, 'entity')
            labels.splice(1, 0, 'entities')
            additionalInfo.splice(1, 0, 'linkAndRegister')
            additionalInfoLabels.splice(1, 0, 'find_existing_entity')
            break;
          case 'single region':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'region')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_region')
            break;
          case 'multiple region':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'regions')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_region')
            break;
          case 'multiple municipality':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'municipalities')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_municipality')
            break;
          case 'single municipality':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'municipality')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_municipality')
            break;
          case 'multiple community':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'communities')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_community')
            break;
          case 'single community':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'community')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_community')
            break;
          case 'multiple village':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'villages')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_village')
            break;
          case 'single village':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'village')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_village')
            break;
          case 'single state':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'state')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_state')
            break;
          case 'multiple state':
            items.splice(1, 0, 'location')
            labels.splice(1, 0, 'states')
            additionalInfo.splice(1, 0, 'link')
            additionalInfoLabels.splice(1, 0, 'find_state')
            break;
          default:
            break;
        }
        this.setState({ loading: false })
      } else {
        this.setState({ loading: false })
      }
    }).catch(err => {
      console.error(err)
      this.setState({ loading: false })
    })
  }

  getAssetClaimsPerDisasterClaim = () => {
    const { session, match: { params: { objectId } } } = this.props
    const verbPath = `WsPdna/getAssetClaimsByDisasterClaim/${session}/${objectId}/ASSET_CLAIM/100/PKID`
    const url = `${window.server}/${verbPath}`
    axios.get(url).then(res => {
      if (res.data.data) {
        if (res.data.data.type && strcmp(res.data.data.type, 'error')) {
          if (strcmp(res.data.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data.data, res.data.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data.data, this.context)
          }
        } else {
          if (isValidArray(res.data.data, 1)) {
            let assetClaims = []
            let assetTypes = []
            res.data.data.forEach(assetClaim => {
              assetClaims.push(assetClaim['ASSET_CLAIM.OBJECT_ID'])
              assetTypes.push(assetClaim['ASSET_CLAIM.ASSET_TYPE_ID'])
            })
            this.setState({ assetClaims, assetTypes })
            getCalculations(session, objectId, assetClaims, 'BASIC', hashHistory, this.context, assetTypes)
            getCalculations(session, objectId, assetClaims, 'DAL', hashHistory, this.context)
          } else {
            this.setState({ assetClaims: [], assetTypes: [] })
            store.dispatch({ type: 'RESET_THE_CALCULATIONS' })
          }
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  getEntityData = () => {
    const { session, match: { params: { objectId } } } = this.props
    const url = `${window.server}/ReactElements/getObjectByLink/${session}/${objectId}/ENTITY/ENTITY_DISASTER_CLAIM/100`
    axios.get(url).then((response) => {
      if (response.data === '') {
        logOutAfterInvalidSession(response, response.data.title, session, hashHistory, this.context)
      } else {
        this.setState({ entityInfoData: response.data })
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  getClaimData = () => {
    this.setState({ loading: true })
    const { match: { params }, objectHierarchy, session } = this.props
    const { tableName } = this.state
    const summaryInfoData = params
    const activeObjArray = objectHierarchy.filter(item => item.active)
    if (isValidArray(activeObjArray, 1)) {

      activeObjArray.forEach(obj => {
        this.setState({ locationObjId: obj.row[`${tableName}.LOCATION_OBJ_ID`] })
        if (obj.row[`${tableName}.LOCATION`]) {
          Object.assign(summaryInfoData, { location: obj.row[`${tableName}.LOCATION`] })
          setTimeout(() => this.setState({ loading: false }), 2500)
        }

        if (obj.row[`${tableName}.DISASTER_NAME`]) {
          Object.assign(summaryInfoData, { name: obj.row[`${tableName}.DISASTER_NAME`] })
          setTimeout(() => this.setState({ loading: false }), 2500)
        }

        if (obj.row[`${tableName}.DT_RECEIVED`]) {
          Object.assign(summaryInfoData, { date: obj.row[`${tableName}.DT_RECEIVED`] })
          setTimeout(() => this.setState({ loading: false }), 2500)
        }
      })
    } else {
      const verbPath = `ReactElements/getRowDataByObjectId/${session}/${params.objectId}/${tableName}`
      const url = `${window.server}/${verbPath}`
      axios.get(url).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            this.setState({ loading: false })
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              alertUser(true, res.data.type.toLowerCase(), res.data.title, res.data.message || '')
            }
          } else {
            if (isValidArray(res.data, 1)) {
              if (res.data[0][`${tableName}.LOCATION`]) {
                Object.assign(summaryInfoData, { location: res.data[0][`${tableName}.LOCATION`] })
                this.setState({ loading: false })
              }
              if (res.data[0][`${tableName}.DISASTER_NAME`]) {
                Object.assign(summaryInfoData, { name: res.data[0][`${tableName}.DISASTER_NAME`] })
                this.setState({ loading: false })
              }
              if (res.data[0][`${tableName}.DT_RECEIVED`]) {
                Object.assign(summaryInfoData, { date: res.data[0][`${tableName}.DT_RECEIVED`] })
                this.setState({ loading: false })
              }
            } else {
              this.setState({ loading: false })
            }
          }
        }
      }).catch(err => {
        this.setState({ loading: false })
        const { response } = err
        handleErrorResponse(response, this.context)
      })
    }

    if (!this.state.loading) {
      this.setState({ summaryInfoData })
    }
  }

  generateSideMenuItems = () => {
    const {
      sideMenuItems: items,
      sideMenuLabels: labels,
      sideMenuClickActions: actions,
      sideMenuAdditionalInfo: additionalInfo,
      sideMenuAdditionalInfoLabels: additionalInfoLabels,
      selectedSideMenuItem: selectedItem
    } = this.state

    return items.map((item, index) => (
      <li style={{ color: '#ffffff' }} key={item} id={item}
        className={strcmp(selectedItem, item) ? `list-item-side list-item-active-side` : 'list-item-side'}
        onClick={() => this.handleSideMenuClick(actions[index], item, additionalInfo[index], additionalInfoLabels[index])}
      >{icons[item]}{getMainLabel(labels[index], this.context)}</li>
    ))
  }
  removeCasePrompt = () => {
    alertUser(true, 'warning', getMainLabel('remove_disaster_case_prompt', this.context) + '?', null,
      () => this.removeClaim(), () => { }, true,
      getMainLabel('yes', this.context), getMainLabel('no', this.context)
    )
  };

  removeClaim = () => {
    const { session, match } = this.props
    const claimObjId = match.params.objectId
    const wsPath = `WsPdna/invalidateDisasterCase/${session}/${claimObjId}`
    const url = `${window.server}/${wsPath}`
    axios.get(url).then(res => {
      if (res.data) {
        alertUser(true, res.data.type.toLowerCase(), res.data.title, res.data.message)
        if (res.data.type === 'SUCCESS') {
          hashHistory.goBack()
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })

  }

  handleSideMenuClick = (actionType, item, additionalInfo, additionalInfoLabel) => {
    const { session, match } = this.props
    const { tableName, target, locationObjId } = this.state
    const claimObjId = match.params.objectId
    const claimStatus = match.params.status
    this.setState({ selectedSideMenuItem: item })
    switch (actionType) {
      // Generating a form
      case 'form': {
        let hideBtns = true
        let formWrapper = undefined
        if (!strcmp(claimStatus, 'final')) {
          hideBtns = 'closeAndDelete'
          formWrapper = EditDisasterClaimFormWrapper
        }
        const urlDataForm = `/ReactElements/getTableFormData/${session}/${claimObjId}/${tableName}`
        const urlSaveForm = `${window.server}/WsPdna/registerDisasterClaim/${session}/${claimObjId}`
        const uiSchema = `/ReactElements/getTableUISchema/${session}/${tableName}`
        const formMethod = `/ReactElements/getTableJSONSchema/${session}/${tableName}`
        const form = <GenericForm params='READ_URL' tableName={tableName} key={`${tableName}_FORM`} id={`${tableName}_FORM`}
          method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm} ddVerbPath={ddVerbPath}
          addSaveFunction={(e) => this.saveClaimForm(e, urlSaveForm, session)} inputWrapper={formWrapper} hideBtns={hideBtns}
        />
        this.setState({ form, grid: undefined, questionnaires: undefined, assetClaim: undefined, calculationGrid: undefined, dalCalculationGrid: undefined })
        break;
      }
      // Generating a grid
      case 'grid': {
        let onRowClick
        let toggleCustomButton = false
        let customButtonFn
        let customButtonLabel
        let additionalButtonFn
        let additionalButtonLabel = ''
        let enableMultiSelect = false
        let minColumnWidth = 140
        if (!strcmp(claimStatus, 'final')) {
          if (!target?.includes('entity')) {
            customButtonLabel = getMainLabel(additionalInfoLabel, this.context)
            if (this.state.controlRemoveBtn) {
              customButtonLabel = getMainLabel(`remove_${additionalInfoLabel.split('_')[1]}`, this.context)
              additionalButtonLabel = getMainLabel(additionalInfoLabel, this.context)
            }
          } else {
            customButtonLabel = getMainLabel(additionalInfoLabel, this.context)
          }
        }
        // Assign an onClick function to the custom grid buttons
        switch (additionalInfo) {
          case 'link':
            if (!strcmp(claimStatus, 'final')) {
              toggleCustomButton = true
            }
            switch (additionalInfoLabel) {
              case 'find_region':
              case 'find_municipality':
              case 'find_community':
              case 'find_village':
              case 'find_state':
                enableMultiSelect = true
                customButtonFn = this.displayLocationGridModal
                if (this.state.controlRemoveBtn) {
                  customButtonFn = this.dropLinkBetweenLocationAndClaimPrompt
                  additionalButtonFn = this.displayLocationGridModal
                }
                break;
              default:
                break;
            }
            break;
          case 'linkAndRegister':
            onRowClick = this.onEntityRowClick
            if (!strcmp(claimStatus, 'final')) {
              toggleCustomButton = true
              customButtonFn = this.displayGridSearchModal
              // additionalButtonFn = this.displayEntityFormModal
              // additionalButtonLabel = getMainLabel('add', this.context)
              additionalButtonFn = this.removeEntityPrompt
              additionalButtonLabel = getMainLabel('remove_entity', this.context)
              enableMultiSelect = true
            }
            break;
          default:
            break;
        }
        const gridType = item.toUpperCase()
        const gridId = `${gridType}_GRID`
        const entityType = this.state.entityInfoData?.[0]?.['ENTITY.ENTITY_TYPE']
        let gridConfig;
        let gridData = `/ReactElements/getObjectsByParentId/${session}/${claimObjId}/${gridType}/100/PKID`
        if (strcmp(item, 'entity')) {
          if (entityType === '1') {
            gridConfig = `/WsPdna/getTableFieldList/${session}/ENTITY/physical`
          } else {
            gridConfig = `/WsPdna/getTableFieldList/${session}/ENTITY/legal`
          }
          gridData = `/ReactElements/getObjectByLink/${session}/${claimObjId}/ENTITY/ENTITY_DISASTER_CLAIM/100`
        } else if (strcmp(item, 'location')) {
          gridData = `/WsPdna/getDataFilteredByOrgUnits/${session}/LOCATION/${locationObjId}`
          gridConfig = `/WsPdna/getTableFieldListCustom/${session}/LOCATION/0`
        }
        const grid =
          <ExportableGrid
            gridType='READ_URL'
            key={gridId}
            id={gridId}
            configTableName={gridConfig}
            dataTableName={gridData}
            toggleCustomButton={toggleCustomButton}
            customButton={customButtonFn}
            customButtonLabel={customButtonLabel}
            additionalButton={additionalButtonFn}
            additionalButtonLabel={additionalButtonLabel}
            customButtonClassName='w-auto'
            additionalButtonClassName='w-auto'
            onRowClickFunct={onRowClick}
            enableMultiSelect={enableMultiSelect}
            onSelectChangeFunct={this.handleRowSelection}
            minColumnWidth={minColumnWidth}
            minHeight={700}
            floatDownloadBtnsToRight
            customSelectedRowStyle={selectedRowStyle}
          />
        this.setState({ grid, questionnaires: undefined, assetClaim: undefined, form: undefined, calculationGrid: undefined, dalCalculationGrid: undefined })
        break;
      }
      case 'assetClaim':
        this.setState({ assetClaim: true, questionnaires: undefined, calculationGrid: undefined, form: undefined, grid: undefined, dalCalculationGrid: undefined })
        break;
      case 'calculationGrid':
        this.setState({ calculationGrid: true, questionnaires: undefined, form: undefined, grid: undefined, assetClaim: undefined, dalCalculationGrid: undefined })
        break;
      case 'dalCalculationGrid':
        this.setState({ dalCalculationGrid: true, questionnaires: undefined, calculationGrid: undefined, form: undefined, grid: undefined, assetClaim: undefined })
        break;
      case 'questionnaires':
        this.setState({ questionnaires: true, assetClaim: undefined, calculationGrid: undefined, form: undefined, grid: undefined, dalCalculationGrid: undefined })
        break;
      default:
        this.setState({ form: undefined, grid: undefined, questionnaires: undefined, assetClaim: undefined, calculationGrid: undefined, dalCalculationGrid: undefined })
        break;
    }
  }

  saveClaimForm = (e, url, session) => {
    if (e && url) {
      const formData = ComponentManager.getStateForComponent('DISASTER_CLAIM_FORM', 'formTableData')
      const data = jsonToURI(flattenObject(formData))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              this.resetClaimSaveState()
              handleErrorResponse(res.data, this.context)
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => this.resetClaimSaveState())
          }
        }
      }).catch(err => {
        this.resetClaimSaveState()
        const { response } = err
        handleErrorResponse(response, this.context)
      })
    }
  }

  resetClaimSaveState = () => {
    resetFormSaveState(this.state.tableName)
  }

  onEntityRowClick = (id, idx, row) => {
    const { tertiaryTableName } = this.state
    const entityObjId = `id=${row[`${tertiaryTableName}.OBJECT_ID`]}`
    const entityType = `type=${row[`${tertiaryTableName}.ENTITY_TYPE`]}`
    hashHistory.push(`/main/dala/entity?${entityObjId}&${entityType}`)
  }

  displayGridSearchModal = () => {
    const { session } = this.props
    const { selectedSideMenuItem } = this.state
    const gridType = selectedSideMenuItem.toUpperCase()
    const gridConfig = `/ReactElements/getTableFieldList/${session}/${gridType}`
    const gridData = `/ReactElements/getTableWithILike/${session}/${gridType}/%searchCriterion/%searchValue/1000/DESC`
    let modalTitle = getMainLabel(`find_existing_${selectedSideMenuItem}`, this.context)

    if (strcmp(selectedSideMenuItem, 'village')) {
      modalTitle = getMainLabel('find_location', this.context)
    }

    this.setState({
      gridSearchModal: <SearchModal ignoreAdditionalStyling gridType={gridType} gridConfig={gridConfig} gridData={gridData}
        minColumnWidth={140} onRowClick={this.onRowClick} modalTitle={modalTitle} closeModal={this.closeGridSearchModal}
      />
    })
  }

  closeGridSearchModal = () => {
    const { selectedSideMenuItem } = this.state
    this.setState({ gridSearchModal: undefined })
    ComponentManager.cleanComponentReducerState(`${selectedSideMenuItem.toUpperCase()}_MODAL_GRID`)
  }

  onRowClick = (id, idx, row) => {
    const { selectedSideMenuItem, tertiaryTableName, quinaryTableName } = this.state
    if (strcmp(selectedSideMenuItem, tertiaryTableName)) {
      this.linkEntityWithDisasterClaimPrompt(row['ENTITY.OBJECT_ID'])
    } else if (strcmp(selectedSideMenuItem, quinaryTableName)) {
      this.linkVillageWithDisasterClaimPrompt(row['VILLAGE.OBJECT_ID'])
    }
  }

  linkEntityWithDisasterClaimPrompt = (selectedEntityObjId) => {
    alertUser(true, 'info', getMainLabel('link_entity_with_disaster_claim_prompt', this.context) + '?', null,
      () => this.linkEntityWithDisasterClaim(selectedEntityObjId), () => { },
      true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
    )
  }

  linkEntityWithDisasterClaim = (selectedEntityObjId) => {
    this.setState({ loading: true })
    const { session, match } = this.props
    const { tertiaryTableName } = this.state
    const claimObjId = match.params.objectId
    const verbPath = `WsPdna/linkObjectAndDisasterClaim/${session}/${selectedEntityObjId}/${claimObjId}/${tertiaryTableName}`
    const url = `${window.server}/${verbPath}`
    axios.get(url).then(res => {
      if (res.data) {
        this.setState({ loading: false })
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            this.resetClaimSaveState()
            handleErrorResponse(res.data, this.context)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title)
          if (strcmp(res.data.type, 'success')) {
            GridManager.reloadGridData(`${this.state.selectedSideMenuItem.toUpperCase()}_GRID`)
            this.setState({ gridSearchModal: undefined })
          }
        }
      }
    }).catch(err => {
      this.setState({ loading: false })
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  displayEntityFormModal = () => {
    const { session, match } = this.props
    const claimObjId = match.params.objectId
    const { tableName, tertiaryTableName } = this.state
    const urlDataForm = `/ReactElements/getTableFormData/${session}/0/${tertiaryTableName}`
    const saveFormVerbPath = `ReactElements/createTableRecord/${session}/${tertiaryTableName}/0/0/${claimObjId}/${tableName}/ENTITY_DISASTER_CLAIM/0`
    const urlSaveForm = `${window.server}/${saveFormVerbPath}`
    const uiSchema = `/ReactElements/getTableUISchema/${session}/${tertiaryTableName}`
    const formMethod = `/ReactElements/getTableJSONSchema/${session}/${tertiaryTableName}`
    const form = <GenericForm params='READ_URL' tableName={tertiaryTableName} key={`${tertiaryTableName}_FORM`} id={`${tertiaryTableName}_FORM`}
      method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm} ddVerbPath={ddVerbPath}
      addSaveFunction={(e) => this.saveEntityForm(e, urlSaveForm, session)} hideBtns='closeAndDelete'
    />

    this.setState({
      entityFormModal: <Modal modalTitle={getMainLabel('register_entity', this.context)}
        modalSize={66} closeModal={() => this.closeEntityFormModal()} modalContent={form}
      />
    })
  }

  closeEntityFormModal = () => {
    this.setState({ entityFormModal: undefined })
  }

  saveEntityForm = (e, url, session) => {
    if (e && url) {
      const data = e.formData
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              this.resetEntitySaveState()
              handleErrorResponse(res.data, this.context)
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, res.data.message, () => this.resetEntitySaveState())
            if (strcmp(res.data.type, 'success')) {
              GridManager.reloadGridData(`${this.state.selectedSideMenuItem.toUpperCase()}_GRID`)
              this.setState({ entityFormModal: undefined })
            }
          }
        }
      }).catch(err => {
        const { response } = err
        handleErrorResponse(response, this.context)
        this.resetEntitySaveState()
      })
    }
  }

  resetEntitySaveState = () => {
    resetFormSaveState(this.state.tertiaryTableName)
  }

  removeEntityPrompt = () => {
    const { selectedGridRows } = this.props
    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', this.context))
    } else if (isValidArray(selectedGridRows, 2)) {
      alertUser(true, 'info', getMainLabel('only_one_entity_can_be_selected', this.context))
    } else {
      const entityObjId = selectedGridRows[0]['ENTITY.OBJECT_ID']
      alertUser(true, 'warning', getMainLabel('remove_entity_prompt', this.context) + '?', null,
        () => this.removeEntity(entityObjId), () => { },
        true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  }

  removeEntity = (entityObjId) => {
    const { match, session } = this.props
    const { selectedSideMenuItem, tableName, tertiaryTableName } = this.state
    const claimObjId = match.params.objectId
    const verbPath = `ReactElements/dropLink/${session}/${claimObjId}/${tableName}/${entityObjId}/${tertiaryTableName}/ENTITY_DISASTER_CLAIM`
    const url = `${window.server}/${verbPath}`
    axios.get(url).then(res => {
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data, this.context)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title)
          this.reloadGrid(selectedSideMenuItem)
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  displayLocationGridModal = () => {
    const { session } = this.props
    const { selectedSideMenuItem, target } = this.state
    const gridType = selectedSideMenuItem.toUpperCase()
    const gridId = `${gridType}_GRID_MODAL`
    const gridConfig = `/ReactElements/getTableFieldList/${session}/${gridType}`
    const codeType = getCodeValue(target.split(' ')[1])
    const gridData = `/ReactElements/getTableWithILike/${session}/${gridType}/LEVEL/${codeType}/1000/DESC`
    const modalTitle = getMainLabel(`find_${selectedSideMenuItem}`, this.context)

    this.setState({
      locationGridModal: <LocationGridModal
        gridId={gridId}
        gridConfig={gridConfig}
        gridData={gridData}
        onRowClick={this.onLocationRowClick}
        modalTitle={modalTitle}
        closeModal={this.closeLocationGridModal}
      />
    })
  }

  closeLocationGridModal = () => {
    this.setState({ locationGridModal: undefined })
    ComponentManager.cleanComponentReducerState('LOCATION_GRID_MODAL')
  }

  onLocationRowClick = (id, idx, row) => {
    this.linkLocationWithDisasterClaimPrompt(row['LOCATION.OBJECT_ID'])
  }

  linkLocationWithDisasterClaimPrompt = (locationObjId) => {
    alertUser(true, 'info', getMainLabel('link_location_with_disaster_claim_prompt', this.context) + '?', null,
      () => this.linkLocationWithDisasterClaim(locationObjId), () => { },
      true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
    )
  }

  linkLocationWithDisasterClaim = locationObjId => {
    this.setState({ loading: true })
    const { session, match } = this.props
    const claimObjId = match.params.objectId
    const verbPath = `WsPdna/linkObjectAndDisasterClaim/${session}/${locationObjId}/${claimObjId}/LOCATION`
    const url = `${window.server}/${verbPath}`
    axios.get(url).then(res => {
      if (res.data) {
        this.setState({ loading: false })
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            this.resetClaimSaveState()
            handleErrorResponse(res.data, this.context)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title)
          if (strcmp(res.data.type, 'success')) {
            GridManager.reloadGridData(`${this.state.selectedSideMenuItem.toUpperCase()}_GRID`)
            this.closeLocationGridModal()
          }
        }
      }
    }).catch(err => {
      this.setState({ loading: false })
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  dropLinkBetweenLocationAndClaimPrompt = () => {
    const { selectedGridRows } = this.props
    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', this.context))
    } else if (isValidArray(selectedGridRows, 2)) {
      alertUser(true, 'info', getMainLabel('select_only_one_grid_row', this.context))
    } else {
      const locationObjId = selectedGridRows[0]['LOCATION.OBJECT_ID']
      alertUser(true, 'warning', getMainLabel('remove_location_prompt', this.context) + '?', null,
        () => this.dropLinkBetweenLocationAndClaim(locationObjId), () => { },
        true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  }

  dropLinkBetweenLocationAndClaim = (locationObjId) => {
    const { tableName, selectedSideMenuItem } = this.state
    const { match, session } = this.props
    const claimObjId = match.params.objectId
    const verbPath = `ReactElements/dropLink/${session}/${claimObjId}/${tableName}/${locationObjId}/LOCATION/LOCATION_DISASTER_CLAIM`
    const url = `${window.server}/${verbPath}`
    axios.get(url).then(res => {
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data, this.context)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title)
          this.reloadGrid(selectedSideMenuItem)
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  handleRowSelection = (selectedRows, gridId) => {
    handleRowSelection(selectedRows, gridId)
  }

  valuateAssetClaimPrompt = (assetClaims) => {
    if (isValidArray(assetClaims, 1)) {
      alertUser(true, 'info', getMainLabel('valuate_asset_claim_prompt', this.context) + '?', null,
        () => this.valuateAssetClaim(assetClaims), () => { }, true,
        getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    } else {
      alertUser(true, 'warning', getMainLabel('no_asset_claim_to_valuate', this.context),
        getMainLabel('no_asset_claim_to_valuate_prompt', this.context) + '?',
        () => this.handleSideMenuClick('assetClaim', 'asset_claim', '', ''),
        () => { }, true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  }

  valuateAssetClaim = objectIds => {
    const { assetClaims, assetTypes } = this.state
    const { session, match: { params: { objectId } } } = this.props
    this.setState({ loading: true })
    const url = `${window.server}/WsPdna/valuate/${session}/${objectId}`
    let data = new URLSearchParams()
    data.append('objectId', objectIds)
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
          alertUser(true, res.data.type.toLowerCase(), res.data.title)
          if (strcmp(res.data.type, 'success')) {
            getCalculations(session, objectId, assetClaims, 'BASIC', hashHistory, this.context, assetTypes)
          }
        }
      }
      this.setState({ loading: false })
    }).catch(err => {
      this.setState({ loading: false })
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }
  valuateDALPrompt = () => {
    const { assetClaims } = this.state
    if (isValidArray(assetClaims, 1)) {
      alertUser(true, 'info', getMainLabel('valuate_asset_claim_prompt', this.context) + '?', null,
        () => this.valuateDAL(assetClaims), () => { }, true,
        getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    } else {
      alertUser(true, 'warning', getMainLabel('no_asset_claim_to_valuate', this.context),
        getMainLabel('no_asset_claim_to_valuate_prompt', this.context) + '?',
        () => this.handleSideMenuClick('assetClaim', '', '', ''),
        () => { }, true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  }
  valuateDAL = () => {
    const { assetClaims } = this.state
    const { session, match: { params: { objectId } } } = this.props
    this.setState({ loading: true })
    const url = `${window.server}/WsPdna/calculateDLCummulative/${session}/${objectId}`
    axios.get(url).then(res => {
      if (res.data) {
        this.setState({ loading: false })
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data, this.context)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title)
          if (strcmp(res.data.type, 'success')) {
            getCalculations(session, objectId, assetClaims, 'DAL', hashHistory, this.context)
          }
        }
      }
    }).catch(err => {
      this.setState({ loading: false })
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  printReport = (reportName) => {
    const { session, match } = this.props
    const verbPath = `WsPdna/generatePdf/${session}/${match.params.objectId}/${reportName}`
    const url = `${window.server}/${verbPath}`
    window.open(url, '_blank')
  }

  reloadGrid = (selectedSideMenuItem) => {
    const gridId = `${selectedSideMenuItem.toUpperCase()}_GRID`
    GridManager.reloadGridData(gridId)
    ComponentManager.setStateForComponent(gridId, null, { rowClicked: undefined, selectedIndexes: [] })
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
  }

  render() {
    const isDevEnv = strcmp(window.location.origin, 'http://192.168.100.160:9099')

    const { match, userGroups, objectTypeId, selectedGridRows, isValuationClicked } = this.props
    const {
      loading, form, grid, assetClaim, tableName, assetClaims, calculationGrid, dalCalculationGrid, selectedSideMenuItem: activeItem,
      locationGridModal, assetClaimFormModal, chosenAssetClaimFormModal, gridSearchModal, entityFormModal, summaryInfoData, questionnaires
    } = this.state

    const isAdmin = userGroups?.includes('PDNA_ADMINISTRATORS');
    let additionalDataContainerClassName = 'single-claim-form-container'
    if (grid) {
      additionalDataContainerClassName = 'single-claim-grid-container'
    } else if (assetClaim || questionnaires) {
      additionalDataContainerClassName = 'data-container-secondary'
    }

    return (
      <div id='container' className={'flex-container-sm'}>
        {loading && <Loading />}
        <div className={`container-sm single-claim-container-sm`}>
          <BackButton to='/main/dala/claim' id={tableName.toLowerCase()} />
          <div className='case-details'>
            {getMainLabel('case_details', this.context)}
          </div>
          {summaryInfoData && (
            <div id='summary-info-container' className={'summary-info-container-side'}>
              <SummaryInfo data={summaryInfoData} entity={this.state.entityInfoData} tableName={tableName.toLowerCase()} />
            </div>
          )}
          <ul className={'list-side'}>
            {this.generateSideMenuItems()}
            {isDevEnv && (
              <li style={{ color: '#ffffff' }} key='questionnaires' id='questionnaires'
                className={strcmp(activeItem, 'questionnaires') ? `list-item-side list-item-active-side` : 'list-item-side'}
                onClick={() => this.handleSideMenuClick('questionnaires', 'questionnaires', '', '')}
              >{icons['questionnaires']}{getMainLabel('questionnaires', this.context)}</li>
            )}
          </ul>
        </div>
        <div className={`sideMenu-data-container ${additionalDataContainerClassName}`}>
          <div>
            {form}
            {form && isAdmin && <button className='removeCase' onClick={this.removeCasePrompt}>
              {getMainLabel('remove_disaster_case', this.context)}
            </button>}
          </div>
          {grid}
          {assetClaim && <AssetClaim match={match} getAssetClaimsPerDisasterClaim={this.getAssetClaimsPerDisasterClaim} />}
          {assetClaim && selectedGridRows.length > 0 && isValuationClicked && (
            <div className='calc-asset-claim-valuation'>
              <CalculationGrid
                valuateAssetClaimPrompt={this.valuateAssetClaimPrompt}
                valuateAssetClaim={this.valuateAssetClaim}
                printReport={this.printReport}
                handleSideMenuClick={this.handleSideMenuClick}
                assetClaims={assetClaims}
                userGroups={userGroups}
                claimStatus={match.params.status}
                context={this.context}
                objectId={this.props.match.params.objectId}
                assetClaimsScreen={true}
              /></div>

          )}
          {calculationGrid && <CalculationGrid
            valuateAssetClaimPrompt={this.valuateAssetClaimPrompt}
            valuateAssetClaim={this.valuateAssetClaim}
            printReport={this.printReport}
            handleSideMenuClick={this.handleSideMenuClick}
            assetClaims={assetClaims}
            userGroups={userGroups}
            claimStatus={match.params.status}
            context={this.context}
            objectId={this.props.match.params.objectId}
          />}
          {dalCalculationGrid && <DALCalculationGrid
            valuateDALPrompt={this.valuateDALPrompt}
            valuateDAL={this.valuateDAL}
            handleSideMenuClick={this.handleSideMenuClick}
            assetClaims={assetClaims}
            userGroups={userGroups}
            claimStatus={match.params.status}
            context={this.context}
          />}
          {questionnaires && <Questionnaires objectId={match.params.objectId} objectTypeId={objectTypeId} hashHistory={hashHistory} />}
        </div>
        {assetClaimFormModal}
        {chosenAssetClaimFormModal}
        {gridSearchModal}
        {locationGridModal}
        {entityFormModal}
      </div>
    )
  }
}

SingleClaim.contextTypes = {
  intl: PropTypes.object.isRequired
}

SingleClaim.propTypes = {
  session: PropTypes.string,
  userGroups: PropTypes.array,
  selectedGridRows: PropTypes.array,
  objectHierarchy: PropTypes.array,
  match: PropTypes.object,
  objectTypeId: PropTypes.number,
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  userGroups: state.permissions.groups,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
  objectHierarchy: state.gridConfig.gridHierarchy,
  objectTypeId: state.selectedClaim.objectTypeId,
  isValuationClicked: state.buttonValuation?.isValuationClicked,
})

export default connect(mapStateToProps)(SingleClaim)