import { React, PropTypes, ComponentManager, ExportableGrid, createHashHistory, axios, redux, connect } from 'perun-core'
const { store } = redux
const hashHistory = createHashHistory()
import getCodeList from '../../helpers/getCodeList'
import { operands, selectedRowStyle } from '../../config/config'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import { strcmp, isValidArray } from '../../helpers/utils'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import icons from '../../svg/icons'

class DisasterSearch extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      name: '',
      dateFrom: '',
      dateTo: '',
      type: '',
      specific: '',
      tableName: 'DISASTER',
      disasterTypeCodeList: 'DISASTER_MAINCLASS',
      disasterTypes: undefined,
      resultsGrid: undefined
    }
  }

  componentDidMount() {
    const { session } = this.props
    const { tableName, disasterTypeCodeList } = this.state
    getCodeList(session, disasterTypeCodeList)
    getObjectTypeId(session, tableName, true)
  }

  componentWillUnmount() {
    ComponentManager.cleanComponentReducerState(`${this.state.tableName}_SEARCH_GRID`)
    store.dispatch({ type: 'RESET_THE_CODE_LIST' })
    store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL' })
  }

  getDependentDropdown = async selectedType => {
    const { session } = this.props
    const { tableName } = this.state
    const wsPath = `WsPdna/getDependentDropdown/${session}/${tableName}/${selectedType}`
    const url = `${window.server}/${wsPath}`
    try {
      const res = await axios.get(url)
      if (res.data?.data && isValidArray(res.data?.data?.items, 1)) {
        const disasterTypes = {}
        res.data.data.items.forEach(disasterType => Reflect.set(disasterTypes, disasterType.CODE_VALUE, disasterType.LBL_TRANSL))
        this.setState({ disasterTypes })
      } else {
        this.setState({ disasterTypes: undefined })
      }
    } catch (err) {
      console.error(err)
    }
  }

  onChange = e => this.setState({ [e.target.name]: e.target.value })

  onTypeChange = e => {
    this.setState({ [e.target.name]: e.target.value, specific: '' })
    this.getDependentDropdown(e.target.value)
  }

  handleSearch = async () => {
    const { session, onRowClick, disasterTypeObjId } = this.props
    const { name, dateFrom, dateTo, type, specific, tableName } = this.state
    const { like, equal, between, and } = operands

    if (!name && !dateFrom && !dateTo && (!type || strcmp(type, '0')) && (!specific || strcmp(specific, '0'))) {
      return
    } else {
      let multipleFilterData = []
      if (name) {
        multipleFilterData.push({ fieldName: 'NAME', fieldValue: name, dbOperand: like, nextLogicOperand: and })
      }
      if (type && !strcmp(type, '0')) {
        multipleFilterData.push({ fieldName: 'TYPE', fieldValue: type, dbOperand: equal, nextLogicOperand: and })
      }
      if (dateFrom && dateTo) {
        const dateSearchObj = { fieldName: 'DATE_FROM', fieldName2: 'DATE_TO', fieldValue: dateFrom, fieldValue2: dateTo, dbOperand: between, nextLogicOperand: and }
        multipleFilterData.push(dateSearchObj)
      }
      if (specific && !strcmp(specific, '0')) {
        multipleFilterData.push({ fieldName: 'TYPE_CODELIST', fieldValue: specific, dbOperand: equal, nextLogicOperand: and })
      }
      const basicData = { OBJECT_TYPE: disasterTypeObjId, ROW_NUM: 1000, SORT_ORDER: 'DESC', SORT_BY_FIELD: 'PKID' }
      const data = new URLSearchParams()
      data.append('multipleFilterData', JSON.stringify(multipleFilterData))
      data.append('basicData', JSON.stringify(basicData))
      const url = `${window.server}/ReactElements/getTableWithMultipleFilters/${session}`
      const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      try {
        const res = await axios(reqConfig)
        if (res.data) {
          if (strcmp(res.data.type, 'error')) {
            if (strcmp(res.data.title, 'Invalid session')) {
              logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
            } else {
              handleErrorResponse(res.data, this.context)
            }
          } else {
            const gridId = `${tableName}_SEARCH_GRID`
            const gridConfig = `/ReactElements/getTableFieldList/${session}/${tableName}`
            ComponentManager.cleanComponentReducerState(gridId)
            const resultsGrid = <ExportableGrid gridType='SEARCH_GRID_DATA' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={res.data}
              minColumnWidth={130} minHeight={250} onRowClickFunct={onRowClick} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
            />
            this.setState({ resultsGrid: undefined }, () => this.setState({ resultsGrid }))
          }
        }
      } catch (err) {
        const { response } = err
        handleErrorResponse(response, this.context)
      }
    }
  }

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      e.preventDefault()
      this.handleSearch()
    }
  }

  generateSearchForm = () => {
    const { disasterTypeCodeList } = this.props
    const { name, dateFrom, dateTo, type, specific, disasterTypes, tableName } = this.state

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
        <div id='search-button-container'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
        </div>
      </div>
    </div>
  }

  render() {
    const { resultsGrid } = this.state

    return <React.Fragment>
      {this.generateSearchForm()}
      {resultsGrid}
    </React.Fragment>
  }
}

DisasterSearch.contextTypes = {
  intl: PropTypes.object.isRequired
}

DisasterSearch.propTypes = {
  session: PropTypes.string,
  disasterTypeCodeList: PropTypes.object,
  onRowClick: PropTypes.func,
  disasterTypeObjId: PropTypes.number,
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  disasterTypeCodeList: state.codes.codeList,
  disasterTypeObjId: state.objectTypeIdByTableName.objectTypeIdSecondLevel
})

export default connect(mapStateToProps)(DisasterSearch)
