import {
  React, PropTypes, ComponentManager, ExportableGrid, Loading,
  axios, createHashHistory, connect, elements
} from 'perun-core'
const hashHistory = createHashHistory()
import { SearchModal } from '../../containers'
import { selectedRowStyle } from '../../config/config'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { strcmp, jsonToURI } from '../../helpers/utils'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../helpers/handleErrorResponse'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import icons from '../../svg/icons'
const { alertUser } = elements

const currentYear = new Date().getFullYear();
const years = [];
for (let year = currentYear - 5; year <= currentYear; year++) {
  years.push(year.toString());
}
class Valuations extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      grid: undefined,
      gridId: '',
      tableName: 'ASSET_TYPE',
      secondaryTableName: 'DAL',
      tertiaryTableName: 'DISASTER_CLAIM',
      quaternaryTableName: 'DISASTER',
      quinaryTableName: 'ENTITY',
      subsectors: ['aquaculture', 'crop', 'forestry', 'livestock', 'items'],
      subsectorValues: ['3', '1', '5', '2', '6'],
      selectedSubsectorValue: '',
      disasterClaimId: '',
      disasterClaimObjId: '',
      disasterName: '',
      disasterObjId: '',
      entityName: '',
      entityObjId: '',
      years: years,
      selectedYear: '',
      disasterClaimSearchModal: undefined,
      disasterSearchModal: undefined,
      entitySearchModal: undefined,
      dateFrom: '',
      dateTo: '',
    }
  }

  componentDidMount() {
    transformTheIdScreen('reports_management', this.context)
    this.generateInitialGrid()
  }

  componentWillUnmount() {
    ComponentManager.cleanComponentReducerState(this.state.gridId)
  }

  displayAllCalculations = () => {
    this.setState({
      selectedSubsectorValue: '',
      disasterClaimId: '',
      disasterClaimObjId: '',
      disasterName: '',
      disasterObjId: '',
      entityName: '',
      entityObjId: '',
      selectedYear: ''
    })
    this.generateInitialGrid()
  }

  generateInitialGrid = async () => {
    this.setState({ loading: true, grid: undefined })
    const { session } = this.props
    const { secondaryTableName } = this.state
    const url = `${window.server}/WsPdna/getAllValuations/${session}`
    const reqConfig = { method: 'post', url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    try {
      const res = await axios(reqConfig)
      if (res.data) {
        this.setState({ loading: false })
        if (strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
          } else {
            handleErrorResponse(res.data, this.context)
          }
        } else {
          if (res.data.data) {
            const gridId = 'RERORTS_GRID'
            ComponentManager.cleanComponentReducerState(gridId)
            const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/DL_CUMULATIVE/0`
            const grid = <ExportableGrid gridType='SEARCH_GRID_DATA' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={res.data.data}
              minHeight={500} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
            />
            this.setState({ grid: undefined }, () => this.setState({ grid, gridId }))
          }
        }
      }
    } catch (err) {
      this.setState({ loading: false })
      const { response } = err
      handleErrorResponse(response, this.context)
    }
  }
  onChange = e => {
    const { name, value } = e.target;

    if (name === 'selectedYear') {
      this.setState({
        [e.target.name]: e.target.value,
        dateFrom: '',
        dateTo: ''
      });
    } else {
      this.setState({
        [e.target.name]: e.target.value
      });
    }
  }
  onDisasterClaimInputClick = e => {
    e.preventDefault()
    const { tertiaryTableName } = this.state
    const modalTitle = getMainLabel(`find_existing_${tertiaryTableName.toLowerCase()}`, this.context)

    this.setState({
      disasterClaimSearchModal: <SearchModal gridType={tertiaryTableName} onRowClick={this.onDisasterClaimRowClick} modalTitle={modalTitle}
        closeModal={this.closeDisasterClaimSearchModal}
      />
    })
  }

  closeDisasterClaimSearchModal = () => this.setState({ disasterClaimSearchModal: undefined })

  onDisasterClaimRowClick = (id, idx, row) => {
    const { tertiaryTableName } = this.state
    const disasterClaimId = row[`${tertiaryTableName}.DISASTER_CLAIM_ID`]
    const disasterClaimObjId = row[`${tertiaryTableName}.OBJECT_ID`]
    this.setState({ disasterClaimId, disasterClaimObjId })
    this.closeDisasterClaimSearchModal()
  }

  onDisasterInputClick = e => {
    e.preventDefault()
    const { quaternaryTableName } = this.state
    const modalTitle = getMainLabel(`find_existing_${quaternaryTableName.toLowerCase()}`, this.context)

    this.setState({
      disasterSearchModal: <SearchModal gridType={quaternaryTableName} onRowClick={this.onDisasterRowClick} modalTitle={modalTitle}
        closeModal={this.closeDisasterSearchModal}
      />
    })
  }

  closeDisasterSearchModal = () => this.setState({ disasterSearchModal: undefined })

  onDisasterRowClick = (id, idx, row) => {
    const { quaternaryTableName } = this.state
    const disasterName = row[`${quaternaryTableName}.NAME`]
    const disasterObjId = row[`${quaternaryTableName}.OBJECT_ID`]
    this.setState({ disasterName, disasterObjId })
    this.closeDisasterSearchModal()
  }

  onEntityInputClick = e => {
    e.preventDefault()
    const { quinaryTableName } = this.state
    const modalTitle = getMainLabel(`find_existing_${quinaryTableName.toLowerCase()}`, this.context)

    this.setState({
      entitySearchModal: <SearchModal gridType={quinaryTableName} onRowClick={this.onEntityRowClick} modalTitle={modalTitle}
        closeModal={this.closeEntitySearchModal}
      />
    })
  }

  closeEntitySearchModal = () => this.setState({ entitySearchModal: undefined })

  onEntityRowClick = (id, idx, row) => {
    const { quinaryTableName } = this.state
    const entityName = row[`${quinaryTableName}.NAME`]
    const entityObjId = row[`${quinaryTableName}.OBJECT_ID`]
    this.setState({ entityName, entityObjId })
    this.closeEntitySearchModal()
  }

  generateSearchForm = () => {
    const {
      subsectors, subsectorValues, selectedSubsectorValue, disasterClaimId, disasterName, entityName, years, selectedYear,
      tableName, secondaryTableName, tertiaryTableName, quaternaryTableName, quinaryTableName, dateFrom, dateTo

    } = this.state
    const minDate = selectedYear ? `${selectedYear}-01-01` : '';
    const maxDate = selectedYear ? `${selectedYear}-12-31` : '';
    return <div id='search-form' className={'form-sm'}>
      <div id='search-values' className={'values-container-secondary-sm reports'}>
        <div id='subsector-search-input' className='mr-2'>
          <label htmlFor='selectedSubsectorValue' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'subsector', this.context)}
          </label>
          <select id='selectedSubsectorValue' name='selectedSubsectorValue' className='form-control no-border-radius'
            onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey} value={selectedSubsectorValue}
          ><option selected value=''>{getMainLabel('select_a_subsector', this.context)}</option>
            {subsectorValues && subsectorValues.map((subsector, i) => (
              <option key={subsector} value={subsector}>{getTableLabel(tableName.toLowerCase(), subsectors[i], this.context)}</option>
            ))}
          </select>
        </div>
        <div id='disaster-claim-search-input' className='mr-2'>
          <label htmlFor='disasterClaimId' className={`control-label input-label-sm`}>
            {getTableLabel(tertiaryTableName.toLowerCase(), 'claim_id', this.context)}
          </label>
          <input type='text' readOnly name='disasterClaimId' id='disasterClaimId' className={`form-control no-border-radius clickable-input-sm`}
            placeholder={getMainLabel('search_for_a_claim', this.context)} title={getMainLabel('click_to_search_for_a_claim', this.context)}
            value={disasterClaimId} onChange={this.onChange} onClick={this.onDisasterClaimInputClick}
          />
        </div>
        <div id='disaster-search-input' className='mr-2'>
          <label htmlFor='disasterName' className={`control-label input-label-sm`}>
            {getTableLabel(quaternaryTableName.toLowerCase(), 'disaster_name', this.context)}
          </label>
          <input type='text' readOnly name='disasterName' id='disasterName' className={`form-control no-border-radius clickable-input-sm`}
            placeholder={getMainLabel('search_for_a_disaster', this.context)} title={getMainLabel('click_to_search_for_a_disaster', this.context)}
            value={disasterName} onChange={this.onChange} onClick={this.onDisasterInputClick}
          />
        </div>
        <div id='entity-search-input' className='mr-2'>
          <label htmlFor='entityName' className={`control-label input-label-sm`}>
            {getTableLabel(quinaryTableName.toLowerCase(), 'entity_name', this.context)}
          </label>
          <input type='text' readOnly name='entityName' id='entityName' className={`form-control no-border-radius clickable-input-sm`}
            placeholder={getMainLabel('search_for_an_entity', this.context)} title={getMainLabel('click_to_search_for_an_entity', this.context)}
            value={entityName} onChange={this.onChange} onClick={this.onEntityInputClick}
          />
        </div>
        <div id='year-search-input' className='mr-2'>
          <label htmlFor='selectedYear' className={`control-label input-label-sm`}>
            {getTableLabel(secondaryTableName.toLowerCase(), 'year', this.context)}
          </label>
          <select id='selectedYear' name='selectedYear' className='form-control no-border-radius'
            onChange={this.onChange} onKeyDown={this.handleSearchByTheEnterKey} value={selectedYear}
          ><option selected value=''>{getMainLabel('select_a_year', this.context)}</option>
            {years && years.map(year => <option key={year} value={year}>{year}</option>)}
          </select>
        </div>
        <div id='date-from-search' className='mr-2'>
          <label htmlFor='dateFrom' className={`control-label input-label-sm`}>
            {getTableLabel('disaster', 'date_from', this.context)}
          </label>
          <input type='date' name='dateFrom' id='dateFrom' className='form-control no-border-radius' value={dateFrom} onChange={this.onChange} min={minDate}
            max={maxDate} disabled={!selectedYear} />
        </div>
        <div id='date-to-search' className='mr-2'>
          <label htmlFor='dateTo' className={`control-label input-label-sm`}>
            {getTableLabel('disaster', 'date_to', this.context)}
          </label>
          <input type='date' name='dateTo' id='dateTo' className='form-control no-border-radius' value={dateTo} onChange={this.onChange} min={minDate}
            max={maxDate} disabled={!selectedYear} />
        </div>
        <div id='search-button-container'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
        </div>
        <div id='display-all-button-container'>
          <button id='displayAll' className={`button-secondary-sm no-border-radius no-border w-auto`} onClick={this.displayAllCalculations}>
            {getMainLabel('display_all_calculations', this.context)}
          </button>
        </div>
      </div>
    </div>
  }

  handleSearchByTheEnterKey = e => {
    if (e.keyCode === 13) {
      this.handleSearch()
    }
  }

  handleSearch = async () => {
    const { session } = this.props
    const { selectedSubsectorValue, selectedYear, disasterClaimObjId, disasterObjId, entityObjId, secondaryTableName, dateFrom, dateTo } = this.state
    if (!selectedSubsectorValue && !selectedYear && !disasterClaimObjId && !disasterObjId && !entityObjId && !dateFrom && !dateTo) {
      return
    } else {
      const searchCriteria = {}
      if (selectedSubsectorValue) {
        Object.assign(searchCriteria, { SUBSECTOR: selectedSubsectorValue })
      }
      if (selectedYear) {
        Object.assign(searchCriteria, { YEAR: selectedYear })
      }
      if (disasterClaimObjId) {
        Object.assign(searchCriteria, { DISASTER_CLAIM_ID: disasterClaimObjId })
      }
      if (disasterObjId) {
        Object.assign(searchCriteria, { DISASTER_ID: disasterObjId })
      }
      if (entityObjId) {
        Object.assign(searchCriteria, { ENTITY_ID: entityObjId })
      }
      if (dateFrom) {
        Object.assign(searchCriteria, { DATE_FROM: dateFrom });
      }
      if (dateTo) {
        Object.assign(searchCriteria, { DATE_TO: dateTo });
      }

      if ((dateFrom && !dateTo) || (!dateFrom && dateTo)) {
        alertUser(true, 'info', getMainLabel('select_dt_from_to', this.context))
        return;
      }

      const data = jsonToURI(searchCriteria)
      const url = `${window.server}/WsPdna/getAllValuations/${session}`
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
            if (res.data.data) {
              const gridId = 'RERORTS_GRID'
              ComponentManager.cleanComponentReducerState(gridId)
              const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/DL_CUMULATIVE/0`
              const grid = <ExportableGrid gridType='SEARCH_GRID_DATA' key={gridId} id={gridId} configTableName={gridConfig} dataTableName={res.data.data}
                heightRatio={0.7} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
              />
              this.setState({ grid: undefined }, () => this.setState({ grid, gridId }))
            }
          }
        }
      } catch (err) {
        const { response } = err
        handleErrorResponse(response, this.context)
      }
    }
  }

  render() {
    const { grid, disasterClaimSearchModal, disasterSearchModal, entitySearchModal, loading } = this.state

    return <>
      <div id='reports-top-container' className='mt-4 mx-5'>
        <div className={`searchGridHolder-sm`}>
          <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2'>{this.generateSearchForm()}</div>
          <div className='col-md-12 mt-1 mb-2'>{grid}</div>
        </div>
      </div>
      {disasterClaimSearchModal}
      {disasterSearchModal}
      {entitySearchModal}
      {loading && <Loading />}
    </>
  }
}

Valuations.contextTypes = {
  intl: PropTypes.object.isRequired
}

Valuations.propTypes = {
  session: PropTypes.string
}

const mapStateToProps = state => ({
  session: state.security.svSession
})

export default connect(mapStateToProps)(Valuations)