import {
  React, PropTypes, ComponentManager, GridManager, GenericForm, Loading,
  axios, createHashHistory, redux, connect
} from 'perun-core'
const hashHistory = createHashHistory()
const { store, lastSelectedItem } = redux
import SubsectorsContainer from './SubsectorsContainer.jsx'
import SearchForm from './SearchForm.jsx'
import Grid from './Grid'
import { AssetDependentDropdown } from '../../containers'
import { MainAssetFormWrapper, SelectedAssetFormWrapper } from '../../containers/FormWrappers'
import { tableName } from './config'
import { getCategoryDropdown, removeAssetTypes, saveAsset } from './utils'
import { ddVerbPath, operands } from '../../config/config'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { strcmp, jsonToURI, flattenObject, resetFormSaveState } from '../../helpers/utils'

class Asset extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      grid: undefined,
      form: undefined,
      name: '',
      category: '',
      selectedSubsector: 'aquaculture',
      selectedSubsectorValue: '3',
      controlRemoveBtn: true
    }
  }

  componentDidMount() {
    const { session } = this.props
    const { selectedSubsectorValue } = this.state
    store.dispatch(lastSelectedItem('resetState'))
    getObjectTypeId(session, tableName)
    this.displayAssetForm(selectedSubsectorValue)
    getCategoryDropdown(session, selectedSubsectorValue)
    transformTheIdScreen('assets_management', this.context)
    this.setRemove();
  }
  setRemove = (value) => {
    const { selectedSubsectorValue } = this.state
    this.setState({ controlRemoveBtn: value })
    this.showAssetInitialGrid(selectedSubsectorValue)
  }

  componentWillUnmount() {
    const { selectedSubsectorValue } = this.state
    const gridId = `INITIAL_${selectedSubsectorValue}_${tableName}_GRID`
    ComponentManager.cleanComponentReducerState(gridId)
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME' })
    store.dispatch({ type: 'RESET_THE_ASSET_CATEGORIES' })
  }

  showAssetInitialGrid = type => {
    const { session } = this.props
    const gridId = `INITIAL_${type}_${tableName}_GRID`
    const gridProps = {
      gridType: 'initial', gridId, assetType: type, session, context: this.context,
      onAssetRowClick: this.onAssetRowClick, removeAssetTypes: this.removeAssetTypes, toggleRemove: this.state.controlRemoveBtn
    }
    const grid = <Grid {...gridProps} />
    this.setState({ grid: undefined }, () => this.setState({ grid }))
  }

  handleSubsectorSelection = (type, value) => {
    const { session } = this.props
    this.setState({ selectedSubsector: type, selectedSubsectorValue: value, category: '' })
    this.showAssetInitialGrid(value)
    this.displayAssetForm(value)
    getCategoryDropdown(session, value)
  }

  generateSubsectorsContainer = () => {
    const { selectedSubsector } = this.state
    return <SubsectorsContainer selectedSubsector={selectedSubsector} tableName={tableName} context={this.context}
      handleSubsectorSelection={this.handleSubsectorSelection}
    />
  }

  onChange = e => this.setState({ [e.target.name]: e.target.value })

  generateSearchForm = () => {
    const { name, category } = this.state
    return <SearchForm name={name} category={category} tableName={tableName} context={this.context}
      onChange={this.onChange} handleSearchByTheEnterKey={this.handleSearchByTheEnterKey} handleSearch={this.handleSearch}
    />
  }

  generateCustomDependencyDropdownComponent = (props) => {
    const setParentState = (additionalFormData) => {
      const formData = ComponentManager.getStateForComponent(props.formId, 'formTableData')
      ComponentManager.setStateForComponent(props.formId, 'formTableData', { ...formData, ...additionalFormData })
      props.formInstance.setState({ formTableData: { ...formData, ...additionalFormData } })
    }
    return <AssetDependentDropdown {...props} setParentState={setParentState} />
  }

  displayAssetForm = async (selectedSubsectorValue, clearData) => {
    const { session } = this.props
    if (clearData) {
      const gridId = `INITIAL_${selectedSubsectorValue}_${tableName}_GRID`
      ComponentManager.setStateForComponent(gridId, null, { rowClicked: undefined, selectedIndexes: [] })
      store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
      store.dispatch({ type: "RESET_THE_ASSET_OBJECT_ID" })
    }
    const formDataWsPath = `WsPdna/getTableFormData/${session}/0/${tableName}`
    const formDataUrl = `${window.server}/${formDataWsPath}`
    const formData = { SUBSECTOR: selectedSubsectorValue }
    const data = jsonToURI(formData)
    const reqConfig = { method: 'post', data, url: formDataUrl, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    try {
      const res = await axios(reqConfig)
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          handleErrorResponse(res.data, this.context)
        } else {
          const urlSaveForm = `${window.server}/WsPdna/registerAssetType/${session}/0`
          const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/${selectedSubsectorValue}`
          const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/${selectedSubsectorValue}`
          const formId = `${tableName}_FORM`
          const form = <GenericForm params='FORM_DATA' tableName={tableName} key={formId} id={formId}
            method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={res.data?.data || {}} ddVerbPath={ddVerbPath}
            addSaveFunction={() => this.saveAsset(urlSaveForm, formId, session)} hideBtns='closeAndDelete'
            customDependencyDropdownComponent={this.generateCustomDependencyDropdownComponent} noValidate
            triggerAutoDependentDropdownOnChange disableInitialDependentDropdown inputWrapper={MainAssetFormWrapper} selectedSubsectorValue={selectedSubsectorValue}
          />

          ComponentManager.cleanComponentReducerState(formId)
          this.setState({ form: undefined }, () => this.setState({ form }))
        }
      }
    } catch (err) {
      handleErrorResponse(err.response, this.context)
    }
  }

  displaySelectedAssetForm = assetObjId => {
    const { session } = this.props
    const { selectedSubsectorValue } = this.state
    const urlSaveForm = `${window.server}/WsPdna/registerAssetType/${session}/${assetObjId}`
    const urlDataForm = `/ReactElements/getTableFormData/${session}/${assetObjId}/${tableName}`
    const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/${selectedSubsectorValue}`
    const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/${selectedSubsectorValue}`
    const formId = `${tableName}_FORM`
    const form = <GenericForm params='READ_URL' tableName={tableName} key={formId} id={formId}
      method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm} ddVerbPath={ddVerbPath} noValidate
      addSaveFunction={() => this.saveAsset(urlSaveForm, formId, session)} addCloseFunction={() => this.displayAssetForm(selectedSubsectorValue, true)}
      customDependencyDropdownComponent={this.generateCustomDependencyDropdownComponent} selectedSubsectorValue={selectedSubsectorValue}
      disableInitialDependentDropdown hideBtns='delete' inputWrapper={SelectedAssetFormWrapper}
    />

    ComponentManager.cleanComponentReducerState(formId)
    this.setState({ form: undefined }, () => this.setState({ form }))
  }

  resetAssetSaveState = () => resetFormSaveState(tableName)

  saveAsset = (url, formId, session) => {
    const { selectedSubsectorValue } = this.state
    const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
    const flatFormData = flattenObject(formData)
    Object.entries(flatFormData).forEach(([key, value]) => {
      if (value === '') {
        flatFormData[key] = undefined
      }
    })
    const data = jsonToURI(flatFormData)
    const params = {
      url, data, session, hashHistory, context: this.context, resetSaveState: this.resetAssetSaveState, reloadGrid: this.reloadGrid,
      displayForm: this.displayAssetForm, selectedSubsectorValue
    }
    saveAsset(params)
  }

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      this.handleSearch()
    }
  }

  handleSearch = async () => {
    const { session, assetTypeObjTypeId } = this.props
    const { name, category } = this.state

    if (!name && (!category || strcmp(category, '0'))) {
      return
    } else {
      const { selectedSubsectorValue } = this.state
      let multipleFilterData = [{ fieldName: 'SUBSECTOR', fieldValue: selectedSubsectorValue, dbOperand: operands.equal }]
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
      try {
        const res = await axios(reqConfig)
        if (res.data) {
          if (res.data.type && strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              handleErrorResponse(res.data, this.context)
              this.showAssetInitialGrid(selectedSubsectorValue)
            }
          } else {
            const gridId = `${tableName}_SEARCH_GRID`
            const gridProps = {
              gridType: 'search', gridId, data: res.data, assetType: selectedSubsectorValue, session,
              onAssetRowClick: this.onAssetRowClick, removeAssetTypes: this.removeAssetTypes, toggleRemove: this.state.controlRemoveBtn, context: this.context
            }
            const grid = <Grid {...gridProps} />
            this.setState({ grid: undefined }, () => this.setState({ grid }))
          }
        }
      } catch (err) {
        const { response } = err
        handleErrorResponse(response, this.context)
        this.showAssetInitialGrid(selectedSubsectorValue)
      }
    }
  }

  removeAssetTypes = (selectedObjIds, selectedSubsectorValue, session) => {
    const params = {
      selectedObjIds, selectedSubsectorValue, session, hashHistory, context: this.context,
      displayAssetForm: this.displayAssetForm, reloadGrid: this.reloadGrid
    }
    removeAssetTypes(params)
  }

  reloadGrid = () => {
    const { selectedSubsectorValue } = this.state
    const gridId = `INITIAL_${selectedSubsectorValue}_${tableName}_GRID`
    GridManager.reloadGridData(gridId)
    ComponentManager.setStateForComponent(gridId, 'selectedIndexes', [])
    store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
  }

  onAssetRowClick = (_id, _idx, row) => {
    const objectId = row[`${tableName}.OBJECT_ID`];
    store.dispatch({ type: "GOT_THE_ASSET_OBJECT_ID", payload: objectId });
    this.displaySelectedAssetForm(objectId);
  }

  render() {
    const { assetRemovalIsPending } = this.props
    const { loading, grid, form, selectedSubsectorValue } = this.state

    return <div id='container' className='height-90-percent overflow-asset-container'>
      <div id='top-container' className='mt-3 mx-5'>
        <div className='row'>
          <div className='col-md-12 d-flex flex-row justify-content-center'>{this.generateSubsectorsContainer()}</div>
        </div>
        <div className={`searchGridHolder-sm`}>
          <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2'>{this.generateSearchForm()}</div>
          <div className='col-md-12 mt-n2 mb-2'>{grid}</div>
        </div>
      </div>
      <div id='bottom-container' className='entity-form-and-grid-container mt-1 mx-5'>
        <div className='row'>
          <div className='col-md-12 mt-3'>
            <div className='resetBtn'>
              <button
                id='search'
                className='reset no-border-radius no-border'
                onClick={() => this.displayAssetForm(selectedSubsectorValue, true)}
              >
                <i className="fas fa-redo-alt" style={{ color: '#ffffff' }}></i>
              </button>
            </div>
            {form}
          </div>
        </div>
      </div>
      {(loading || assetRemovalIsPending) && <Loading />}
    </div>
  }
}

Asset.contextTypes = {
  intl: PropTypes.object.isRequired
}

Asset.propTypes = {
  session: PropTypes.string,
  selectedGridRows: PropTypes.array,
  assetTypeObjTypeId: PropTypes.number,
  assetRemovalIsPending: PropTypes.bool
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  selectedGridRows: state.selectedGridRows.selectedGridRows,
  assetTypeObjTypeId: state.objectTypeIdByTableName.objectTypeId,
  assetRemovalIsPending: state.assetActions.isPending
})
export default connect(mapStateToProps)(Asset)