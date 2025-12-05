import {
  React, PropTypes, ComponentManager, GridManager, ExportableGrid, GenericForm, Modal,
  axios, createHashHistory, elements, redux, connect, Loading
} from 'perun-core'
const hashHistory = createHashHistory()
const { alertUser } = elements
const { store } = redux
import Map from '../Map/Map'
import { CalculationDetails } from './AssetClaimData'
import { AssetTypeFormWrapper } from '../../containers/FormWrappers'
import { ddVerbPath, operands, selectedRowStyle } from '../../config/config'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { strcmp, isValidArray, flattenObject, jsonToURI, resetFormSaveState, handleRowSelection } from '../../helpers/utils'
import { getCoordinates } from '../../helpers/coordinates'
import icons from '../../svg/icons'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import CldWrapper from './CldWrapper'

class AssetClaim extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      tableName: 'ASSET_CLAIM',
      secondaryTableName: 'CLD_BASIC',
      tertiaryTableName: 'DISASTER_CLAIM',
      calculationDetails: undefined,
      grid: undefined,
      form: undefined,
      showMap: false,
      claimItemForm: undefined,
      showExistingAdditionalCldGridModal: false,
      existingAdditionalCldGridModal: undefined,
      resultsGrid: undefined,
      subsector: '',
      assetClaimObjId: 0,
      assetTypeObjId: 0,
      cldObjId: 0,
      categories: {},
      name: '',
      category: '',
      loading: false,
      selectedCategory: '',
      assetClaimWithAssetTypesArr: [],
      selectedAssetClaim: '',
    }
  }

  componentDidMount() {
    const { match: { params: { status, objectId } }, session } = this.props
    const { tertiaryTableName } = this.state
    this.setRemove();
    getObjectTypeId(session, 'ASSET_TYPE', true)
    getCoordinates(session, objectId, this.context, hashHistory, tertiaryTableName)
    if (!strcmp(status, 'final')) {
      this.generateForm()
    }
    this.createClaimWithTypesSimple()
    transformTheIdScreen('claim_management', this.context)
  }

  setRemove = (value) => {
    this.generateGrid()
  }

  toggleCaseValuation = () => {
    store.dispatch({ type: 'TOGGLE_BUTTON_CASE_VALUATION' });
  };

  componentWillUnmount() {
    const { tableName, tertiaryTableName } = this.state
    const gridId = `${tableName}_GRID`
    const formId = `${tableName}_FORM`
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
    ComponentManager.cleanComponentReducerState(gridId)
    ComponentManager.cleanComponentReducerState(formId)
    store.dispatch({ type: `RESET_THE_${tertiaryTableName}_COORDINATES` })
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL' })
  }

  removeAssetClaim = selectedGridRows => {
    const { session, getAssetClaimsPerDisasterClaim } = this.props
    const { tableName } = this.state
    const gridId = `${tableName}_GRID`
    this.setState({ loading: true })
    const url = `${window.server}/WsPdna/invalidateAssetClaim/${session}/${selectedGridRows[0]['ASSET_CLAIM.OBJECT_ID']}`
    axios.get(url).then((res) => {
      this.setState({ loading: false })
      if (strcmp(res.data.type, 'success')) {
        ComponentManager.setStateForComponent(gridId, null, { rowClicked: undefined, selectedIndexes: [] })
        store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
        alertUser(true, 'success', res.data?.title || '', res.data?.message || '', () => {
          GridManager.reloadGridData(gridId)
          getAssetClaimsPerDisasterClaim()
          this.generateForm(true)
        })
      } else {
        const resType = res.data?.type?.toLowerCase() || 'info'
        alertUser(true, resType, res.data?.title || '', res.data?.message || '')
      }
    }).catch(err => {
      console.error(err)
      this.setState({ loading: false })
      alertUser(true, 'error', err)
    })
  }

  removeAssetClaimPrompt = () => {
    const { selectedGridRows } = this.props
    if (!isValidArray(selectedGridRows, 1)) {
      alertUser(true, 'info', getMainLabel('select_one_grid_row', this.context))
    } else if (isValidArray(selectedGridRows, 2)) {
      alertUser(true, 'info', getMainLabel('select_only_one_grid_row', this.context))
    } else {
      alertUser(true, 'warning', getMainLabel('remove_asset_claim_prompt', this.context) + '?', '',
        () => this.removeAssetClaim(selectedGridRows), () => { },
        true, getMainLabel('yes', this.context), getMainLabel('no', this.context)
      )
    }
  }

  createClaimWithTypesSimple = () => {
    const { session, match: { params: { objectId } } } = this.props
    const gridData = window.server + `/WsPdna/getAssetClaimsByDisasterClaim/${session}/${objectId}/ASSET_CLAIM/100/PKID`
    axios.get(gridData).then((res) => {
      let assetSubsector = []
      let assetClaims = []
      let assetTypeId = []
      res.data?.data?.map(el => {
        assetSubsector.push(el['ASSET_CLAIM.SUBSECTOR'])
        assetClaims.push(el['ASSET_CLAIM.OBJECT_ID'])
        assetTypeId.push(el['ASSET_CLAIM.ASSET_TYPE_ID']);
      })
      const tableName = 'ASSET_TYPE'
      let assetClaimWithAssetTypesArr = this.state.assetClaimWithAssetTypesArr
      assetTypeId.forEach((claim, i) => {
        const verbPath = `ReactElements/getRowDataByObjectId/${session}/${claim}/${tableName}`
        const url = `${window.server}/${verbPath}`
        axios.get(url).then(res => {
          if (res.data && isValidArray(res.data, 1)) {
            const assetClaimWithAssetTypes = {
              assetClaimId: assetClaims[i],
              assetTypeId: assetTypeId[i],
              subsector: res.data[0][`${tableName}.SUBSECTOR`],
              category: res.data[0][`${tableName}.CATEGORY`],
              type: res.data[0][`${tableName}.TYPE`]
            }
            assetClaimWithAssetTypesArr.push(assetClaimWithAssetTypes)
          }
          this.setState({ assetClaimWithAssetTypesArr: assetClaimWithAssetTypesArr })
        }).catch(err => {
          console.error(err)
        })
      })
    })
  }

  generateGrid = () => {
    const { session, match: { params: { objectId, status } } } = this.props
    let customButton
    let customButtonLabel = ''
    let additionalButton
    let additionalButtonLabel = ''
    if (!strcmp(status, 'final')) {
      customButton = this.removeAssetClaimPrompt
      customButtonLabel = getMainLabel('remove_case_asset', this.context)
      additionalButton = this.showMap
      additionalButtonLabel = getMainLabel('show_map', this.context)
    } else {
      customButton = this.showMap
      customButtonLabel = getMainLabel('show_map', this.context)
    }

    const { tableName } = this.state
    const gridId = `${tableName}_GRID`
    const gridConfig = `/ReactElements/getTableFieldList/${session}/${tableName}`
    const gridData = `/WsPdna/getAssetClaimsByDisasterClaim/${session}/${objectId}/${tableName}/100/PKID`
    const grid = <ExportableGrid className='registered-case-assets' gridType='READ_URL' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={gridData}
      onRowClickFunct={this.onAssetClaimRowClick} minColumnWidth={190} minHeight={200} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
      toggleCustomButton customButton={customButton} customButtonClassName='w-auto' customButtonLabel={customButtonLabel}
      additionalButton={additionalButton} additionalButtonLabel={additionalButtonLabel} additionalButtonClassName='w-auto'
      enableMultiSelect onSelectChangeFunct={this.handleRowSelection} customToolbarDescription={getMainLabel('saved_case_assets', this.context)}
    />

    ComponentManager.setStateForComponent(gridId, null, {
      onRowClickFunct: this.onAssetClaimRowClick, customButton: this.showMap, rowClicked: undefined, selectedIndexes: [],
    })

    this.setState({ grid })
  }

  handleRowSelection = (selectedRows, gridId) => handleRowSelection(selectedRows, gridId)

  showMap = () => {
    const { disasterClaimCoordinates } = this.props
    if (this.state.showMap) {
      return false
    } else {
      if (isValidArray(disasterClaimCoordinates, 1)) {
        this.setState({ showMap: true })
      } else {
        alertUser(true, 'info', getMainLabel('no_valid_coordinates_found', this.context))
      }
    }
  }

  closeMap = () => this.setState({ showMap: false })

  onAssetClaimRowClick = (id, idx, row) => {
    store.dispatch({ type: 'RESET_BUTTON_CASE_VALUATION' });
    if (this.state.assetClaimWithAssetTypesArr.length > 0) {
      this.state.assetClaimWithAssetTypesArr.map(el => {
        if (el['assetClaimId'] === row['ASSET_CLAIM.OBJECT_ID']) {
          this.setState({ selectedCategory: el['category'] })
        }
      })
    }
    const { match: { params: { objectId } }, session, userGroups, calculations } = this.props

    const { tableName, showMap, claimItemForm } = this.state
    if (showMap) {
      this.setState({ showMap: false })
    }

    ComponentManager.setStateForComponent(id, 'selectedIndexes', [idx])
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[row], id] })
    const assetClaimObjId = row[`${tableName}.OBJECT_ID`]
    const assetTypeObjId = row[`${tableName}.ASSET_TYPE_ID`]
    const cldObjId = row[`${tableName}.CLD_OBJECT_ID`] || 0
    const subsector = row[`${tableName}.SUBSECTOR`]
    this.setState({ subsector, assetClaimObjId, assetTypeObjId, cldObjId })
    if (calculations && isValidArray(calculations, 1)) {
      const calculation = calculations.find(calculation => calculation.ASSET_CLAIM_ID === assetClaimObjId)
      this.setState({ selectedAssetClaim: calculation });
      if (calculation) {
        this.displayCalculationDetails(calculation)
      }
    }
    this.displayChosenAssetClaimForm(assetClaimObjId, objectId)
    if (!userGroups?.includes('REGISTRATORS')) {
      this.displayClaimItemForm(assetClaimObjId, assetTypeObjId, cldObjId)
    }
  }

  displayCalculationDetails = calculation => {
    const calculationDetails = <CalculationDetails calculation={calculation} context={this.context} />
    this.setState({ calculationDetails })
  }

  displayChosenAssetClaimForm = (chosenAssetClaimObjId, assetClaimParentId) => {
    const { match: { params: { status, objectId } }, session } = this.props
    const { tableName } = this.state
    const formDataWsPath = `WsPdna/getTableFormData/${session}/${chosenAssetClaimObjId}/${tableName}`
    const formDataUrl = `${window.server}/${formDataWsPath}`
    const reqConfig = { method: 'post', url: formDataUrl, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          handleErrorResponse(res.data, this.context)
        } else {
          const unitType = res.data?.data.damaged_destroyed_units?.UNIT
          const assetType = res.data.data.ASSET_TYPE_ID
          const urlSaveForm = `${window.server}/WsPdna/registerAssetClaim/${session}/${assetClaimParentId}/${chosenAssetClaimObjId}`
          const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/control`
          const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/${chosenAssetClaimObjId}`
          const formId = `${tableName}_FORM`
          const hideBtns = strcmp(status, 'draft') ? 'delete' : true
          const disableForm = strcmp(status, 'final')
          const form = <GenericForm params='FORM_DATA' tableName={tableName} key={formId} id={formId} className='asset-claim-form'
            method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={res.data?.data || {}} ddVerbPath={ddVerbPath}
            addSaveFunction={() => this.saveAssetClaimForm(urlSaveForm, formId, session, objectId)} addCloseFunction={() => this.generateForm(true)}
            inputWrapper={AssetTypeFormWrapper} hideBtns={hideBtns} disableForm={disableForm} claimStatus={status} unitType={unitType} closeMap={this.closeMap} assetType={assetType}
          />

          ComponentManager.cleanComponentReducerState(formId)
          this.setState({ form: undefined }, () => this.setState({ form }))
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
    })
  }

  displayClaimItemForm = (assetClaimObjId, assetTypeObjId, cldObjId, formData) => {
    const { match: { params: { status, objectId } }, session } = this.props
    const { tableName, secondaryTableName } = this.state
    const urlSaveForm = `${window.server}/WsPdna/registerCld/${session}/${cldObjId}`
    const formMethod = `/WsPdna/getTableJSONSchema/${session}/${secondaryTableName}/${assetClaimObjId}`
    let uiSchema = `/WsPdna/getTableUISchema/${session}/${secondaryTableName}/${assetClaimObjId}`
    let isExisting = false
    let addCustomOutsideButtonFunction = () => this.getCategoryDropdown()
    let addCustomOutsideButtonName = getMainLabel('find_existing_additional_cld', this.context)
    if (strcmp(status, 'FINAL')) {
      addCustomOutsideButtonFunction = undefined
      addCustomOutsideButtonName = ''
    }
    if (formData) {
      uiSchema = `/WsPdna/getTableUISchema/${session}/${secondaryTableName}/${assetClaimObjId}_existing`
      isExisting = true
      const formId = `${secondaryTableName}_FORM`
      const hideBtns = strcmp(status, 'draft') ? 'delete' : true
      const disableForm = strcmp(status, 'final')
      const args = { urlSaveForm, session, objectId, assetTypeObjId, assetClaimObjId, cldObjId, formId, tableName, secondaryTableName, isExisting }
      const form = <GenericForm params='FORM_DATA' key={formId} id={formId} method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={formData}
        addSaveFunction={() => this.saveClaimItemForm(args)} addCloseFunction={this.closeClaimItemForm} hideBtns={hideBtns} disableForm={disableForm}
        addCustomOutsideButtonFunction={addCustomOutsideButtonFunction} addCustomOutsideButtonName={addCustomOutsideButtonName}
        className='asset-claim-valuation-form' inputWrapper={CldWrapper}
      />

      ComponentManager.cleanComponentReducerState(formId)
      this.setState({ claimItemForm: undefined }, () => this.setState({ claimItemForm: form }))
    } else {
      const formDataWsPath = `WsPdna/getTableFormData/${session}/${cldObjId}/${secondaryTableName}`
      const formDataUrl = `${window.server}/${formDataWsPath}`
      const data = jsonToURI({ ASSET_CLAIM_ID: assetClaimObjId })
      const reqConfig = { method: 'post', url: formDataUrl, data, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            handleErrorResponse(res.data, this.context)
          } else {
            const formId = `${secondaryTableName}_FORM`
            const args = { urlSaveForm, session, objectId, assetTypeObjId, assetClaimObjId, cldObjId, formId, tableName, secondaryTableName, isExisting }
            const hideBtns = strcmp(status, 'draft') ? 'delete' : true
            const disableForm = strcmp(status, 'final')
            const form = <GenericForm params='FORM_DATA' key={formId} id={formId} method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={res.data?.data || {}}
              addSaveFunction={() => this.saveClaimItemForm(args)} addCloseFunction={this.closeClaimItemForm} hideBtns={hideBtns} disableForm={disableForm}
              addCustomOutsideButtonFunction={addCustomOutsideButtonFunction} addCustomOutsideButtonName={addCustomOutsideButtonName}
              className='asset-claim-valuation-form' inputWrapper={CldWrapper}
            />

            ComponentManager.cleanComponentReducerState(formId)
            this.setState({ claimItemForm: undefined }, () => this.setState({ claimItemForm: form }))
          }
        }
      }).catch(err => {
        const { response } = err
        handleErrorResponse(response, this.context)
      })
    }
  }

  onAssetTypeRowClick = (_id, _idx, row) => {

    const { subsector, assetClaimObjId, assetTypeObjId, cldObjId } = this.state
    const formData = ComponentManager.getStateForComponent('CLD_BASIC_FORM', "formTableData");

    // Crop
    if (strcmp(subsector, '1')) {
      Object.assign(formData, {
        PRICES_AND_COSTS: {
          ...formData['PRICES_AND_COSTS'],
          REPLACEMENT_COST: row['ASSET_TYPE.REPLACEMENT_COST_UNIT'],
          RECOVERY_COST: row['ASSET_TYPE.STANDARD_RECOVERY'],
          STD_INCOME_PER_UNIT: row['ASSET_TYPE.STD_INCOME_PER_UNIT']
        },
        OBJECT_ID: cldObjId,
      })
      // Livestock 
    } else if (strcmp(subsector, '2')) {
      Object.assign(formData, {
        PRICES_AND_COSTS: {
          ...formData['PRICES_AND_COSTS'],
          REPLACEMENT_COST: row['ASSET_TYPE.REPLACEMENT_COST_UNIT'],
          RECOVERY_COST: row['ASSET_TYPE.STANDARD_RECOVERY'],
          STD_INCOME_PER_UNIT: row['ASSET_TYPE.STD_INCOME_PER_UNIT']
        },
        OBJECT_ID: cldObjId,
      })
      // Aquaculture
    } else if (strcmp(subsector, '3')) {
      Object.assign(formData, {
        PRICES_AND_COSTS: {
          ...formData['PRICES_AND_COSTS'],
          REPLACEMENT_COST: row['ASSET_TYPE.REPLACEMENT_COST_UNIT'],
          RECOVERY_COST: row['ASSET_TYPE.STANDARD_RECOVERY'],
          STD_INCOME_PER_UNIT: row['ASSET_TYPE.STD_INCOME_PER_UNIT']
        },
        OBJECT_ID: cldObjId,
      })
    } else if (strcmp(subsector, '5')) {
      Object.assign(formData, {
        OBJECT_ID: cldObjId,
      })
      // Items
    } else if (strcmp(subsector, '6')) {
      Object.assign(formData, {
        PRICES_AND_COSTS: {
          ...formData['PRICES_AND_COSTS'],
          REPLACEMENT_COST: row['ASSET_TYPE.REPLACEMENT_COST_UNIT'],
        },
        OBJECT_ID: cldObjId,
      })
    }
    ComponentManager.setStateForComponent('CLD_BASIC_FORM', "formTableData", formData);

    this.displayClaimItemForm(assetClaimObjId, assetTypeObjId, cldObjId, formData)
    this.closeExistingAdditionalCldGridModal()
  }

  closeClaimItemForm = () => {
    this.setState({ claimItemForm: undefined, subsector: '', assetClaimObjId: 0, assetTypeObjId: 0, cldObjId: 0 })
  }

  generateInitialCldGrid = (changeWsParam) => {
    let wsParam = 'SUBSECTOR'
    if (changeWsParam) {
      wsParam = 'CATEGORY'
    }
    const { session } = this.props
    const { subsector, selectedCategory } = this.state
    const tableName = 'ASSET_TYPE'
    const gridId = `INITIAL_${tableName}_SEARCH_GRID`
    const gridConfig = `/WsPdna/getTableFieldList/${session}/${tableName}/${changeWsParam ? selectedCategory : subsector}`
    const gridData = `/ReactElements/getTableWithMultipleFilters/${session}/ASSET_TYPE/${wsParam}/AND/${changeWsParam ? selectedCategory : subsector}/100/PKID/DESC`
    const resultsGrid = <ExportableGrid gridType='READ_URL' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={gridData}
      onRowClickFunct={this.onAssetTypeRowClick} minColumnWidth={260} minHeight={220} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
    />

    ComponentManager.cleanComponentReducerState(gridId)
    this.setState({ resultsGrid: undefined }, () => this.setState({ resultsGrid }))
  }

  getCategoryDropdown = () => {
    const { session } = this.props
    const { subsector } = this.state
    const tableName = 'ASSET_TYPE'
    const url = `${window.server}/WsPdna/getDependentDropdown/${session}/${tableName}/${subsector}`
    axios.get(url).then(res => {
      if (res.data.data && res.data.data.items && isValidArray(res.data.data.items, 1)) {
        const categories = {}
        res.data.data.items.forEach(category => Reflect.set(categories, category.CODE_VALUE, category.LBL_TRANSL))
        this.setState({ categories }, () => this.getExistingAdditionalCld())
      }
    }).catch(err => console.error(err))
  }

  handleSearch = () => {
    const { session, assetTypeObjTypeId } = this.props
    const { name, category, subsector } = this.state
    const tableName = 'ASSET_TYPE'
    if (!name && !category) {
      return
    } else {
      const multipleFilterData = [{ fieldName: 'SUBSECTOR', fieldValue: subsector, dbOperand: operands.equal }]
      if (name) {
        multipleFilterData.push({ fieldName: 'NAME', fieldValue: name, dbOperand: operands.like, nextLogicOperand: operands.and })
      }
      if (category && !strcmp(category, '0')) {
        multipleFilterData.push({ fieldName: 'CATEGORY', fieldValue: category, dbOperand: operands.like, nextLogicOperand: operands.and })
      }
      const basicData = { OBJECT_TYPE: assetTypeObjTypeId, ROW_NUM: 1000, SORT_ORDER: 'DESC', SORT_BY_FIELD: 'PKID' }
      const data = new URLSearchParams()
      data.append('multipleFilterData', JSON.stringify(multipleFilterData))
      data.append('basicData', JSON.stringify(basicData))
      const url = `${window.server}/ReactElements/getTableWithMultipleFilters/${session}`
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          const gridId = `${tableName}_SEARCH_GRID`
          ComponentManager.cleanComponentReducerState(gridId)
          const gridConfig = `/WsPdna/getTableFieldList/${session}/${tableName}/${subsector}`
          const resultsGrid = <ExportableGrid gridType='SEARCH_GRID_DATA' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={res.data}
            onRowClickFunct={this.onAssetTypeRowClick} minHeight={220} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
          />
          this.setState({ resultsGrid: undefined }, () => this.setState({ resultsGrid }))
        }
      }).catch(err => {
        console.error(err)
        alertUser(true, 'error', err)
        this.generateInitialCldGrid(subsector)
      })
    }
  }

  handleSearchByTheEnterKey = (e) => {
    if (e.keyCode === 13) {
      e.preventDefault()
      this.handleSearch()
    }
  }

  onChange = e => {
    this.setState({ [e.target.name]: e.target.value })
  }

  getExistingAdditionalCld = () => {
    this.setState({ showExistingAdditionalCldGridModal: true }, () => this.generateInitialCldGrid(true))
  }

  closeExistingAdditionalCldGridModal = () => {
    this.setState({ showExistingAdditionalCldGridModal: false, name: '', category: '' })
  }

  saveClaimItemForm = args => {
    const { tableName, tertiaryTableName } = this.state
    const { urlSaveForm, session, objectId, assetTypeObjId, assetClaimObjId, cldObjId, formId, secondaryTableName, isExisting } = args
    let formData = ComponentManager.getStateForComponent(formId, 'formTableData')
    formData.ASSET_TYPE_ID = assetTypeObjId
    formData.ASSET_CLAIM_ID = assetClaimObjId
    formData.CLD_ID = formData.OBJECT_ID
    if (isExisting) {
      formData.EXISTING = true
    }
    const data = jsonToURI(flattenObject(formData))
    const reqConfig = { method: 'post', data, url: urlSaveForm, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data, this.context)
            resetFormSaveState(secondaryTableName)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title)
          resetFormSaveState(secondaryTableName)
          if (isExisting) {
            this.displayClaimItemForm(assetClaimObjId, assetTypeObjId, cldObjId)
          }
          if (strcmp(res.data.type, 'success')) {
            getCoordinates(session, objectId, this.context, hashHistory, tertiaryTableName)
          }
          GridManager.reloadGridData(`${tableName}_GRID`)
        }
      }
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, this.context)
      resetFormSaveState(secondaryTableName)
    })
  }

  generateForm = clearData => {
    this.closeClaimItemForm()
    const { session, match: { params: { objectId, status } } } = this.props
    const { tableName } = this.state
    if (clearData) {
      ComponentManager.setStateForComponent(`${tableName}_GRID`, null, { rowClicked: undefined, selectedIndexes: [] })
      store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
    }
    const urlDataForm = `/ReactElements/getTableFormData/${session}/0/${tableName}`
    const urlSaveForm = `${window.server}/WsPdna/registerAssetClaim/${session}/${objectId}/0`
    const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/0`
    const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/0`
    const formId = `${tableName}_FORM`
    const form = <GenericForm params='READ_URL' tableName={tableName} key={formId} id={formId} className='asset-claim-form'
      method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm} ddVerbPath={ddVerbPath}
      addSaveFunction={() => this.saveAssetClaimForm(urlSaveForm, formId, session, objectId, true)} inputWrapper={AssetTypeFormWrapper} claimStatus={status} hideBtns='closeAndDelete' closeMap={this.closeMap}
    />

    ComponentManager.cleanComponentReducerState(formId)
    this.setState({ form: undefined, calculationDetails: undefined }, () => this.setState({ form }))
  }

  onFormSave = (objectId) => {
    const { tableName, tertiaryTableName } = this.state
    const { getAssetClaimsPerDisasterClaim, session } = this.props
    const gridId = `${tableName}_GRID`
    getAssetClaimsPerDisasterClaim();
    GridManager.reloadGridData(gridId)
    this.closeClaimItemForm()
    resetFormSaveState(tableName)
    this.generateForm(true)
    this.createClaimWithTypesSimple()
    getCoordinates(session, objectId, this.context, hashHistory, tertiaryTableName)
  }
  saveAssetClaimForm = (url, formId, session, objectId) => {
    const { tableName } = this.state
    if (url) {
      const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
      const data = jsonToURI(flattenObject(formData))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              handleErrorResponse(res.data, this.context)
              resetFormSaveState(tableName)
            }
          } else {
            alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => {
              this.onFormSave(objectId)
            }, () => {
              this.onFormSave(objectId)
            })
          }
        }
      }).catch(err => {
        const { response } = err
        handleErrorResponse(response, this.context)
        resetFormSaveState(tableName)
      })
    }
  }

  render() {
    const { loading, categories, resultsGrid, grid, form, showMap, claimItemForm, showExistingAdditionalCldGridModal } = this.state
    const { disasterClaimCoordinates, isValuationClicked } = this.props
    const modalContent = (
      <div id='asset-type-search-container' className='mt-3 mx-5'>
        <div className={`searchGridHolder-sm`}>
          <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2'>
            <div id='search-form' className={'form-sm'}>
              <div id='search-values' className={'values-container-secondary-sm'}>
                <div id='name-search-input' className='mr-2'>
                  <label htmlFor='name' className={`control-label input-label-sm`}>
                    {getTableLabel('asset_type', 'name', this.context)}
                  </label>
                  <input type='text' name='name' id='name' className='form-control' style={{ borderTopRightRadius: '0', borderBottomRightRadius: '0' }}
                    onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey}
                  />
                </div>
                <div id='category-search-input' className='mr-0'>
                  <label htmlFor='category' className={`control-label input-label-sm`}>
                    {getTableLabel('asset_type', 'category', this.context)}
                  </label>
                  <select id='category' name='category' className='form-control no-border-radius'
                    onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey}
                  ><option selected value='0'>Select a category</option>
                    {categories && Object.keys(categories).map((key, index) => (
                      <option key={key} value={key}>{Object.values(categories)[index]}</option>
                    ))}
                  </select>
                </div>
                <div id='search-button-container'>
                  <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
                </div>
              </div>
            </div>
          </div>
          <div className='col-md-12 mt-n2 mb-2'>{resultsGrid}</div>
        </div>
      </div>
    )

    return <>
      {loading && <Loading />}
      <div className={`asset-claim-grid-container-main mt-n2 mb-2 p-3`}>{grid}</div>

      <div className='mt-1 p-3'>
        {showMap && disasterClaimCoordinates && <div id='map-container' className='map-container d-flex flex-column flex-wrap'>
          <button id='close-map' className='ml-auto close-btn' onClick={this.closeMap}>&#10799;</button>
          <Map />
        </div>}
        <div className='resetBtn'>
          {!showMap && form && (
            <button
              id='search'
              className='reset no-border-radius no-border'
              onClick={() => this.generateForm(true)}
            >
              <i className="fas fa-redo-alt" style={{ color: '#ffffff' }}></i>
            </button>
          )}
          {form}
        </div>
      </div>
      {!showMap && claimItemForm && <div className='mt-1 p-3 find-existing-val-details'>{claimItemForm}</div>}
      {claimItemForm &&
        <div className='case-valuation no-border'>
          <button
            id='show-grid'
            className='showValuation no-border'
            onClick={this.toggleCaseValuation}
          >
            {!isValuationClicked ? <><i className="fas fa-plus"></i> {getTableLabel('asset_claim', 'show_valuation', this.context)}</> : <><i className="fas fa-minus"></i> {getTableLabel('asset_claim', 'hide_valuation', this.context)}</>}
          </button>

        </div>
      }
      {showExistingAdditionalCldGridModal && (
        <Modal modalTitle={getMainLabel('existing_additional_cld', this.context)}
          modalSize={90} closeModal={() => this.closeExistingAdditionalCldGridModal()} modalContent={modalContent}
        />
      )
      }
    </>
  }
}

AssetClaim.contextTypes = {
  intl: PropTypes.object.isRequired
}

AssetClaim.propTypes = {
  session: PropTypes.string,
  selectedGridRows: PropTypes.array,
  userGroups: PropTypes.array,
  match: PropTypes.object,
  getAssetClaimsPerDisasterClaim: PropTypes.func,
  calculations: PropTypes.array,
  disasterClaimCoordinates: PropTypes.array,
}

const mapStateToProps = state => ({
  calculations: state.calculations.calculations,
  session: state.security.svSession,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
  userGroups: state.permissions.groups,
  disasterClaimCoordinates: state.coordinates.disasterClaimCoordinates?.coordinates,
  assetTypeObjTypeId: state.objectTypeIdByTableName.objectTypeIdSecondLevel,
  arrayOfTypes: state.assetClaimWithTypes.assetClaimWithAssetTypes,
  isValuationClicked: state.buttonValuation?.isValuationClicked,

})

export default connect(mapStateToProps)(AssetClaim)