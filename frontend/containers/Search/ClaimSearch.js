import { React, PropTypes, ComponentManager, ExportableGrid, createHashHistory, axios, elements, redux, connect } from 'perun-core'
const hashHistory = createHashHistory()
const { alertUser } = elements
const { store } = redux
import { operands, selectedRowStyle } from '../../config/config'
import getCodeList from '../../helpers/getCodeList'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { strcmp, isValidArray } from '../../helpers/utils'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import icons from '../../svg/icons'

class ClaimSearch extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      resultsGrid: undefined,
      tableName: 'DISASTER_CLAIM',
      secondaryTableName: 'DISASTER',
      disasterTypeCodeList: 'DISASTER_MAINCLASS',
      claimTargets: ['location', 'entity'],
      claimTargetsValues: ['location', 'legal'],
      selectedTargetType: 'location',
      selectedTargetTypeValue: 'location',
      claimStatusSearchValues: ['FINAL', 'DRAFT'],
      claimStatusSearchNames: ['final', 'draft'],
      claimTargetSearchValues: ['1', '2', '3', '4', '5',],
      claimTargetSearchNames: ['entity', 'state', 'region', 'municipality', 'community'],
      id: '',
      status: '',
      target: '',
      disasterType: '',
      specificDisaster: ''
    }
  }

  componentDidMount() {
    const { session } = this.props
    const { tableName, disasterTypeCodeList } = this.state
    getObjectTypeId(session, tableName, true)
    getCodeList(session, disasterTypeCodeList)
  }

  componentWillUnmount() {
    ComponentManager.cleanComponentReducerState(`${this.state.tableName}_SEARCH_GRID`)
    store.dispatch({ type: 'RESET_THE_CODE_LIST' })
    store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL' })
  }

  generateSearchForm = () => {
    const { disasterTypeCodeList } = this.props
    const { id, status, target, disasterType, specificDisaster, disasterTypes, tableName, secondaryTableName } = this.state

    return <div id='search-form' className={'form-sm'}>
      <div id='search-values' className={'values-container-secondary-sm'}>
        <div id='disaster-type-search-input' className='mr-2'>
          <label htmlFor='disasterType' className={`control-label input-label-sm`}>
            {getTableLabel(secondaryTableName.toLowerCase(), 'type', this.context)}
          </label>
          <select id='disasterType' name='disasterType' className='form-control no-border-radius' onChange={this.onDisasterTypeChange}
            onKeyDown={this.handleSearchByTheEnterKey} value={disasterType}
          >
            <option selected value='0'>{getMainLabel('select_a_class', this.context)}</option>
            {disasterTypeCodeList && Object.keys(disasterTypeCodeList).map((key, index) => (
              <option key={key} value={key}>{Object.values(disasterTypeCodeList)[index]}</option>
            ))}
          </select>
        </div>
        {disasterTypes && <div id='specific-disaster-search-input' className='mr-2'>
          <label htmlFor='specificDisaster' className={`control-label input-label-sm`}>
            {getTableLabel(secondaryTableName.toLowerCase(), 'specific', this.context)}
          </label>
          <select id='specificDisaster' name='specificDisaster' className='form-control no-border-radius' onChange={this.onChange}
            onKeyDown={this.handleSearchByTheEnterKey} value={specificDisaster}
          >
            <option selected value='0'>{getMainLabel('select_a_type', this.context)}</option>
            {disasterTypes && Object.keys(disasterTypes).map((key, index) => (
              <option key={key} value={key}>{Object.values(disasterTypes)[index]}</option>
            ))}
          </select>
        </div>}
        <div id='id-search-input' className='mr-2'>
          <label htmlFor='id' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'id', this.context)}
          </label>
          <input type='text' name='id' id='id' className='form-control' style={{ borderTopRightRadius: '0', borderBottomRightRadius: '0' }}
            value={id} onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey}
          />
        </div>
        <div id='status-search-input' className='mr-2'>
          <label htmlFor='status' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'status', this.context)}
          </label>
          <select name='status' id='status' className='form-control no-border-radius' value={status} onChange={this.onChange}>
            <option selected value='0'>{getMainLabel('select_a_status', this.context)}</option>
            {this.generateStatusSearchValuesDropdown()}
          </select>
        </div>
        <div id='target-search-input' className='mr-2'>
          <label htmlFor='target' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'target', this.context)}
          </label>
          <select name='target' id='target' className='form-control no-border-radius' value={target} onChange={this.onChange}>
            <option selected value='0'>{getMainLabel('select_a_target', this.context)}</option>
            {this.generateTargetSearchValuesDropdown()}
          </select>
        </div>
        <div id='search-button-container'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
        </div>
      </div>
    </div>
  }

  getDependentDropdown = async selectedType => {
    const { session } = this.props
    const { secondaryTableName } = this.state
    const wsPath = `WsPdna/getDependentDropdown/${session}/${secondaryTableName}/${selectedType}`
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

  generateStatusSearchValuesDropdown = () => {
    const { tableName, claimStatusSearchNames, claimStatusSearchValues } = this.state
    return claimStatusSearchValues.map((singleValue, index) => (
      <option key={singleValue} value={singleValue}>{getTableLabel(tableName.toLowerCase(), claimStatusSearchNames[index], this.context)}</option>
    ))
  }

  generateTargetSearchValuesDropdown = () => {
    const { tableName, claimTargetSearchNames, claimTargetSearchValues } = this.state
    return claimTargetSearchValues.map((singleValue, index) => (
      <option key={singleValue} value={singleValue}>{getTableLabel(tableName.toLowerCase(), 'target.' + claimTargetSearchNames[index], this.context)}</option>
    ))
  }

  getDisasterObjIds = async (disasterType, specificDisaster) => {
    const { session } = this.props
    const url = `${window.server}/WsPdna/getDisastersObjIds/${session}`
    const data = new URLSearchParams()
    data.append('DISASTER_MAINCLASS', disasterType)
    if (specificDisaster) {
      data.append('SPECIFIC_DISASTER', specificDisaster)
    }
    const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    try {
      const res = await axios(reqConfig)
      if (res?.data && isValidArray(res?.data, 1)) {
        this.setState({ disasterObjIds: res.data })
      } else {
        this.setState({ disasterObjIds: undefined })
      }
    } catch (err) {
      console.error(err)
      this.setState({ disasterObjIds: undefined })
    }
  }

  onChange = e => {
    this.setState({ [e.target.name]: e.target.value })
    if (strcmp(e.target.name, 'specificDisaster')) {
      const value = strcmp(e.target.value, '0') ? '' : e.target.value
      this.getDisasterObjIds(this.state.disasterType, value)
    }
  }

  onDisasterTypeChange = e => {
    this.setState({ [e.target.name]: e.target.value, specificDisaster: '' })
    this.getDependentDropdown(e.target.value)
    this.getDisasterObjIds(e.target.value, '')
  }

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      this.handleSearch()
    }
  }

  handleSearch = async () => {
    const { session, onRowClick, claimObjTypeId } = this.props
    const { id, status, target, disasterType, specificDisaster, disasterObjIds, tableName } = this.state
    const { like, equal, and, or } = operands

    if (!id && (!status || strcmp(status, '0')) && (!target || strcmp(target, '0')) && !isValidArray(disasterObjIds, 1)) {
      if (((disasterType && !strcmp(disasterType, '0')) || (specificDisaster && !strcmp(specificDisaster, '0'))) && !disasterObjIds) {
        alertUser(true, 'info', 'No disasters found for the specified Class/Type')
      } else {
        return
      }
    } else {
      let multipleFilterData = []
      if (id) {
        multipleFilterData.push({ fieldName: 'DISASTER_CLAIM_ID', fieldValue: id, dbOperand: like, nextLogicOperand: and })
      }
      if (status && !strcmp(status, '0')) {
        multipleFilterData.push({ fieldName: 'STATUS', fieldValue: status, dbOperand: equal, nextLogicOperand: and })
      }
      if (target && !strcmp(target, '0')) {
        multipleFilterData.push({ fieldName: 'TARGET', fieldValue: target, dbOperand: equal, nextLogicOperand: and })
      }
      if (isValidArray(disasterObjIds, 1)) {
        const nextLogicOperand = disasterObjIds.length === 1 ? and : or
        disasterObjIds.forEach(objId => multipleFilterData.push({ fieldName: 'DISASTER_ID', fieldValue: objId, dbOperand: equal, nextLogicOperand }))
      }
      const basicData = { OBJECT_TYPE: claimObjTypeId, ROW_NUM: 1000, SORT_ORDER: 'DESC', SORT_BY_FIELD: 'PKID' }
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

  render() {
    const { resultsGrid } = this.state

    return <React.Fragment>
      {this.generateSearchForm()}
      {resultsGrid}
    </React.Fragment>
  }
}

ClaimSearch.contextTypes = {
  intl: PropTypes.object.isRequired
}

ClaimSearch.propTypes = {
  session: PropTypes.string,
  disasterTypeCodeList: PropTypes.object,
  onRowClick: PropTypes.func,
  claimObjTypeId: PropTypes.number,
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  disasterTypeCodeList: state.codes.codeList,
  claimObjTypeId: state.objectTypeIdByTableName.objectTypeIdSecondLevel
})

export default connect(mapStateToProps)(ClaimSearch)
