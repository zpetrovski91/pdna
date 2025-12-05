import { React, PropTypes, ComponentManager, ExportableGrid, createHashHistory, axios, redux, connect } from 'perun-core'
const { store } = redux
const hashHistory = createHashHistory()
import { selectedRowStyle } from '../../config/config'
import { getSearchCriteriaByTableName } from '../../config/searchCriteriaConfig'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import { getTableLabel } from '../../helpers/labels'
import { strcmp } from '../../helpers/utils'
import icons from '../../svg/icons'

class EntitySearch extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      type: '',
      name: '',
      identity_code: '',
      phone: '',
      mobile: '',
      tableName: 'ENTITY',
      entityType: '',
      resultsGrid: undefined
    }
  }

  componentDidMount() {
    const { selectedTargetType, session } = this.props
    const { tableName } = this.state
    getObjectTypeId(session, tableName, true)
    selectedTargetType && selectedTargetType.includes('legal') ?
      this.setState({ type: '2', entityType: 'legal' }) :
      this.setState({ type: '1', entityType: 'physical' })
  }

  componentWillUnmount() {
    ComponentManager.cleanComponentReducerState(`${this.state.tableName}_SEARCH_GRID`)
    store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL' })
  }

  onChange = e => this.setState({ [e.target.name]: e.target.value })

  handleSearch = async () => {
    const { session, onRowClick } = this.props
    const { type, name, identity_code, phone, mobile } = this.state

    if (!name && !identity_code && !phone && !mobile) {
      return
    } else {
      const { tableName, entityType } = this.state
      const data = new URLSearchParams()
      data.append('ENTITY_TYPE', type)
      if (name) {
        data.append('ENTITY_NAME', name)
      }
      if (identity_code) {
        data.append('IDENTITY_CODE', identity_code)
      }
      if (phone) {
        data.append('PHONE', phone)
      }
      if (mobile) {
        data.append('MOBILE', mobile)
      }
      data.append('TABLE_NAME', 'ENTITY')
      const url = `${window.server}/WsPdna/getDisasterClaimsWithMultipleFiltersOrgUnit/${session}`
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
            ComponentManager.cleanComponentReducerState(gridId)
            const gridConfig = `/WsPdna/getTableFieldList/${session}/${tableName}/${entityType}`
            const resultsGrid = <ExportableGrid gridType='SEARCH_GRID_DATA' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={res.data}
              minHeight={220} onRowClickFunct={onRowClick} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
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
    const criteria = getSearchCriteriaByTableName(this.state.tableName)

    return <div id='search-form' className={`form-secondary-sm p-2 mt-2`}>
      <div id='search-values' className='d-flex flex-row justify-content-start search-values-container'>
        {criteria.map((criterion, index) => (
          <div key={index} id={`${criterion.value.toLowerCase()}-search-input`} className={index === criteria.length - 1 ? 'mr-0' : 'mr-2'}>
            <label htmlFor={criterion.value.toLowerCase()} className={`control-label input-label-sm`}>
              {getTableLabel('entity', criterion.label, this.context)}
            </label>
            <input key={index} type='text' name={criterion.value.toLowerCase()} id={criterion.value.toLowerCase()}
              className='form-control no-border-radius' style={{ borderTopLeftRadius: index === 0 && '5px', borderBottomLeftRadius: index === 0 && '5px' }}
              onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey} value={this.state[criterion.value.toLowerCase()]}
            />
          </div>
        ))}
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

EntitySearch.contextTypes = {
  intl: PropTypes.object.isRequired
}

EntitySearch.propTypes = {
  session: PropTypes.string,
  onRowClick: PropTypes.func,
  selectedTargetType: PropTypes.string
}

const mapStateToProps = state => ({
  session: state.security.svSession
})

export default connect(mapStateToProps)(EntitySearch)
