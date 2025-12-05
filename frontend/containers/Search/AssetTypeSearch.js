import {
  React, PropTypes, ComponentManager, GridManager, ExportableGrid, GenericForm, Modal,
  elements, redux, axios, connect
} from 'perun-core'
const { store } = redux
const { alertUser } = elements
import { AssetDependentDropdown } from '../'
import { handleErrorResponse } from '../../helpers/handleErrorResponse'
import { ddVerbPath, operands, selectedRowStyle } from '../../config/config'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import { strcmp, isValidArray, flattenObject, jsonToURI, resetFormSaveState } from '../../helpers/utils'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import icons from '../../svg/icons'

class AssetTypeSearch extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      tableName: 'ASSET_TYPE',
      name: '',
      category: '',
      subsectors: ['aquaculture', 'crop', 'forestry', 'livestock', 'items'],
      subsectorValues: ['3', '1', '5', '2', '6'],
      selectedSubsector: 'aquaculture',
      selectedSubsectorValue: '3',
      categories: undefined,
      resultsGrid: undefined,
      assetFormModal: undefined
    }
  }

  componentDidMount() {
    const { session } = this.props
    const { selectedSubsectorValue, tableName } = this.state
    getObjectTypeId(session, tableName, true)
    this.getCategoryDropdown(selectedSubsectorValue)
    this.generateInitialGrid(selectedSubsectorValue)
  }

  componentWillUnmount() {
    const { tableName } = this.state
    ComponentManager.cleanComponentReducerState(`${tableName}_SEARCH_GRID`)
    ComponentManager.cleanComponentReducerState(`INITIAL_${tableName}_SEARCH_GRID`)
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL' })
  }

  generateInitialGrid = selectedSubsectorValue => {
    const { session, onRowClick } = this.props
    const { tableName } = this.state
    const gridId = `INITIAL_${tableName}_SEARCH_GRID`
    const gridConfig = `/WsPdna/getTableFieldList/${session}/${tableName}/${selectedSubsectorValue}`
    const gridData = `/ReactElements/getTableWithMultipleFilters/${session}/ASSET_TYPE/SUBSECTOR/AND/${selectedSubsectorValue}/100/PKID/DESC`
    const resultsGrid = <ExportableGrid gridType='READ_URL' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={gridData}
      onRowClickFunct={onRowClick} toggleCustomButton customButton={() => this.displayAssetFormModal(selectedSubsectorValue, gridId)}
      customButtonLabel={getMainLabel('add', this.context)} customButtonClassName='w-auto' minColumnWidth={260} minHeight={220} floatDownloadBtnsToRight
      customSelectedRowStyle={selectedRowStyle}
    />

    ComponentManager.cleanComponentReducerState(gridId)
    this.setState({ resultsGrid: undefined }, () => this.setState({ resultsGrid }))
  }

  generateCustomDependencyDropdownComponent = (props) => {
    const setParentState = (additionalFormData) => {
      const formData = ComponentManager.getStateForComponent(props.formId, 'formTableData')
      ComponentManager.setStateForComponent(props.formId, 'formTableData', { ...formData, ...additionalFormData })
      props.formInstance.setState({ formTableData: { ...formData, ...additionalFormData } })
    }
    return <AssetDependentDropdown {...props} setParentState={setParentState} />
  }

  displayAssetFormModal = (selectedSubsectorValue, gridId) => {
    const { session } = this.props
    const { tableName } = this.state
    const formDataWsPath = `WsPdna/getTableFormData/${session}/0/${tableName}`
    const formDataUrl = `${window.server}/${formDataWsPath}`
    const formData = { SUBSECTOR: selectedSubsectorValue }
    const data = jsonToURI(formData)
    const reqConfig = { method: 'post', data, url: formDataUrl, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          handleErrorResponse(res.data, this.context)
        } else {
          const urlSaveForm = `${window.server}/WsPdna/registerAssetType/${session}/0`
          const uiSchema = `/WsPdna/getTableUISchema/${session}/${tableName}/${selectedSubsectorValue}`
          const formMethod = `/WsPdna/getTableJSONSchema/${session}/${tableName}/${selectedSubsectorValue}`
          const formId = `${tableName}_FORM`
          const form = <GenericForm params='FORM_DATA' tableName={tableName} key={formId} id={formId} className='asset-search-registration-form'
            method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={res.data?.data || {}} ddVerbPath={ddVerbPath}
            addSaveFunction={(e) => this.saveAssetForm(e, urlSaveForm, formId, gridId)} hideBtns='closeAndDelete'
            customDependencyDropdownComponent={this.generateCustomDependencyDropdownComponent}
            disableInitialDependentDropdown triggerAutoDependentDropdownOnChange
          />

          store.dispatch({ type: 'SECONDARY_MODAL_IS_ACTIVE' })
          this.setState({
            assetFormModal: <Modal modalTitle={getMainLabel('register_new_asset', this.context)}
              closeModal={this.closeAssetFormModal} modalContent={form} forceCloseOnEsc
            />
          })
        }
      }
    }).catch(err => {
      console.error(err)
      alertUser(true, 'error', 'Something went wrong', err)
    })
  }

  closeAssetFormModal = () => {
    store.dispatch({ type: 'SECONDARY_MODAL_IS_CLOSED' })
    this.setState({ assetFormModal: undefined })
  }

  saveAssetForm = (e, url, formId, gridId) => {
    if (e && url) {
      const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
      const data = jsonToURI(flattenObject(formData))
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      axios(reqConfig).then(res => {
        if (res.data) {
          const resType = res.data?.type?.toLowerCase() || 'info'
          if (strcmp(resType, 'error')) {
            alertUser(true, 'error', res.data.title || '', res.data.message || '', () => this.resetAssetSaveState())
          } else {
            alertUser(true, resType, res.data.title || '', res.data.message || '', () => {
              GridManager.reloadGridData(gridId)
              ComponentManager.setStateForComponent(gridId, 'selectedIndexes', [])
              store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], gridId] })
            })
            this.resetAssetSaveState()
            this.closeAssetFormModal()
          }
        }
      }).catch(err => {
        console.error(err)
        const title = err.response?.data?.title || ''
        const message = err.response?.data?.message || ''
        alertUser(true, 'error', title, message, () => this.resetAssetSaveState())
      })
    }
  }

  resetAssetSaveState = () => {
    resetFormSaveState(this.state.tableName)
  }

  generateSubsectorsContainer = () => {
    const { subsectors, subsectorValues, selectedSubsector, tableName } = this.state
    return <ul className='nav nav-pills'>
      {subsectors.map((subsector, index) => (
        <li key={index} id={subsector} className='nav-item nav-item-search-modal'>
          <button className={`nav-link h5 ${strcmp(selectedSubsector, subsector) ? 'active' : ''}`}
            style={{ marginBottom: '0', display: 'flex', justifyContent: 'center', alignItems: 'center' }}
            onClick={() => this.handleSubsectorSelection(subsector, subsectorValues[index])}
          >{icons[subsector]}{getTableLabel(tableName.toLowerCase(), subsector, this.context)}
          </button>
        </li>
      ))}
    </ul>
  }

  getCategoryDropdown = subsector => {
    const { session } = this.props
    const { tableName } = this.state
    let url = `${window.server}/${ddVerbPath}`
    url = url.replace('%session', session)
    url = url.replace('%tableName', tableName)
    url = url.replace('%selectedVal', subsector)
    axios.get(url).then(res => {
      if (res.data?.data?.items && isValidArray(res.data.data.items, 1)) {
        const categories = {}
        res.data.data.items.forEach(category => Reflect.set(categories, category.CODE_VALUE, category.LBL_TRANSL))
        this.setState({ categories })
      }
    }).catch(err => console.error(err))
  }

  handleSubsectorSelection = (type, value) => {
    this.setState({ selectedSubsector: type, selectedSubsectorValue: value, category: '' })
    this.getCategoryDropdown(value)
    this.generateInitialGrid(value)
  }

  onChange = e => this.setState({ [e.target.name]: e.target.value })

  handleSearch = () => {
    const { session, onRowClick, assetTypeObjTypeId } = this.props
    const { name, category, tableName } = this.state

    if (!name && !category) {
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
      axios(reqConfig).then(res => {
        if (res.data) {
          const gridId = `${tableName}_SEARCH_GRID`
          ComponentManager.cleanComponentReducerState(gridId)
          const gridConfig = `/WsPdna/getTableFieldList/${session}/${tableName}/${selectedSubsectorValue}`
          const resultsGrid = <ExportableGrid gridType='SEARCH_GRID_DATA' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={res.data}
            onRowClickFunct={onRowClick} minHeight={220} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
          />
          this.setState({ resultsGrid: undefined }, () => this.setState({ resultsGrid }))
        }
      }).catch(err => {
        console.error(err)
        alertUser(true, 'error', err)
        this.showAssetInitialGrid(selectedSubsectorValue)
      })
    }
  }

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      e.preventDefault()
      this.handleSearch()
    }
  }

  generateSearchForm = () => {
    const { name, category, tableName, categories } = this.state

    return <div id='search-form' className={'form-sm'}>
      <div id='search-values' className={'values-container-secondary-sm'}>
        <div id='name-search-input' className='mr-2'>
          <label htmlFor='name' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'name', this.context)}
          </label>
          <input type='text' name='name' id='name' className='form-control' style={{ borderTopRightRadius: '0', borderBottomRightRadius: '0' }}
            value={name} onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey}
          />
        </div>
        <div id='category-search-input' className='mr-0'>
          <label htmlFor='category' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'category', this.context)}
          </label>
          <select id='category' name='category' className='form-control no-border-radius'
            onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey} value={category}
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
  }

  render() {
    const { resultsGrid, assetFormModal } = this.state

    return <div id='asset-type-search-container' className='mt-3 mx-5 asset-type-search-container'>
      <div className='row'>
        <div className='col-md-12 d-flex flex-row justify-content-center'>{this.generateSubsectorsContainer()}</div>
      </div>
      <div className={`searchGridHolder-sm`}>
        <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2'>{this.generateSearchForm()}</div>
        <div className='col-md-12 mt-n2 mb-2'>{resultsGrid}</div>
      </div>
      {assetFormModal}
    </div>
  }
}

AssetTypeSearch.contextTypes = {
  intl: PropTypes.object.isRequired
}

AssetTypeSearch.propTypes = {
  session: PropTypes.string,
  onRowClick: PropTypes.func,
  assetTypeObjTypeId: PropTypes.number,
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  assetTypeObjTypeId: state.objectTypeIdByTableName.objectTypeIdSecondLevel
})

export default connect(mapStateToProps)(AssetTypeSearch)
