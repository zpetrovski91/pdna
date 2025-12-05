import {
    React, PropTypes, ComponentManager, GridManager, ExportableGrid, Modal, Loading, DependencyDropdown,
    elements, axios, createHashHistory, redux, connect
} from 'perun-core'
const hashHistory = createHashHistory()
const { store, lastSelectedItem } = redux
const { alertUser } = elements
import { selectedRowStyle } from '../../config/config'
import { logOutAfterInvalidSession, handleErrorResponse } from '../../helpers/handleErrorResponse'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { strcmp, isValidArray, handleRowSelection } from '../../helpers/utils'
import { getLocationDependencyDropdownProps } from '../../helpers/location'
import getObjectTypeId from '../../helpers/getObjectTypeId'
import getCodeList from '../../helpers/getCodeList'
import icons from '../../svg/icons'

let objId = undefined

class SearchByDisaster extends React.Component {
    constructor(props) {
        super(props)
        this.myRef = React.createRef();
        this.state = {
            loading: false,
            grid: undefined,
            form: undefined,
            name: '',
            dateFrom: '',
            dateTo: '',
            locationName: '',
            locationObjId: '',
            type: '',
            specific: '',
            tableName: 'DISASTER',
            disasterTypeCodeList: 'DISASTER_MAINCLASS',
            disasterTypes: undefined,
            locationModal: undefined,
            selectedDetailsType: '',
            controlRemoveBtn: true,
            disasterModal: false
        }
    }

    componentDidMount() {
        const { session } = this.props
        const { tableName } = this.state
        this.showDisasterTypeInitialGrid()
        store.dispatch(lastSelectedItem('resetState'))
        getObjectTypeId(session, tableName)
        getCodeList(this.props.session, this.state.disasterTypeCodeList)
        transformTheIdScreen('disaster_management', this.context)
    }

    UNSAFE_componentWillReceiveProps(nextProps) {
        const { secondaryModalIsActive, weAreRegisteringAClaimFromDisasterManagement } = nextProps
        if ((this.props.secondaryModalIsActive !== secondaryModalIsActive) && secondaryModalIsActive && !weAreRegisteringAClaimFromDisasterManagement) {
            store.dispatch({ type: 'SHOULD_SEARCH_MODAL_CLOSE_ON_ESC', payload: false })
        } else if ((this.props.secondaryModalIsActive !== secondaryModalIsActive) && !secondaryModalIsActive) {
            store.dispatch({ type: 'SHOULD_SEARCH_MODAL_CLOSE_ON_ESC', payload: true })
        }
    }

    componentWillUnmount() {
        const { tableName } = this.state
        ComponentManager.cleanComponentReducerState(`${tableName}_GRID`)
        ComponentManager.setStateForComponent(`${tableName}_GRID`, null, { rowClicked: undefined, selectedIndexes: [] })
        store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
        store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
        store.dispatch({ type: 'RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME' })
        document.removeEventListener('mousedown', this.handleClickOutside);
    }

    generateSearchForm = () => {
        const { disasterTypeCodeList } = this.props
        const { name, dateFrom, dateTo, locationName, type, specific, disasterTypes, tableName } = this.state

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
                <div id='location-search-input' className='mr-2'>
                    <label htmlFor='locationName' className={`control-label input-label-sm`}>
                        {getTableLabel(tableName.toLowerCase(), 'location', this.context)}
                    </label>
                    <input type='text' readOnly name='locationName' id='locationName' className={`form-control no-border-radius clickable-input-sm`}
                        placeholder={getMainLabel('search_for_a_location', this.context)} title={getMainLabel('click_to_search_for_a_location', this.context)}
                        value={locationName} onChange={this.onChange} onClick={this.onInputClick}
                    />
                </div>
                <div id='search-button-container'>
                    <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={this.handleSearch}>{icons.search}</button>
                </div>
            </div>
        </div>
    }

    getDependentDropdown = selectedType => {
        const { session } = this.props
        const { tableName } = this.state
        const wsPath = `WsPdna/getDependentDropdown/${session}/${tableName}/${selectedType}`
        const url = `${window.server}/${wsPath}`
        axios.get(url).then(res => {
            if (res.data?.data && isValidArray(res.data.data?.items, 1)) {
                const disasterTypes = {}
                res.data.data.items.forEach(disasterType => Reflect.set(disasterTypes, disasterType.CODE_VALUE, disasterType.LBL_TRANSL))
                this.setState({ disasterTypes })
            } else {
                this.setState({ disasterTypes: undefined })
            }
        }).catch(err => console.error(err))
    }

    showDisasterTypeInitialGrid = () => {

        const { session } = this.props
        const { tableName } = this.state
        const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/${tableName}/0`
        const gridData = `/WsPdna/getDataFilteredByOrgUnits/${session}/${tableName}/0`
        const gridId = `${tableName}_GRID`
        const grid =
            <ExportableGrid
                className='disasters-grid'
                gridType='READ_URL'
                key={gridId} id={gridId}
                configTableName={gridConfig}
                dataTableName={gridData}
                onRowClickFunct={this.onDisasterTypeRowClick}
                onSelectChangeFunct={this.handleRowSelection}
                minHeight={200}
                floatDownloadBtnsToRight
                customSelectedRowStyle={selectedRowStyle}
                customToolbarDescription={getMainLabel('saved_disasters', this.context)}
            />

        ComponentManager.cleanComponentReducerState(gridId)
        this.setState({ grid: undefined }, () => this.setState({ grid }))
    }

    handleRowSelection = (selectedRows, gridId) => {
        handleRowSelection(selectedRows, gridId)
    }

    onInputClick = e => {
        e.preventDefault()
        const { rootLocation } = this.props
        const dependencyDropdownProps = getLocationDependencyDropdownProps(rootLocation.value)
        const title = getMainLabel('search_for_a_location', this.context)
        const modalContent = <div className='h4 text-center'>
            <DependencyDropdown {...dependencyDropdownProps} />
            <div className='h6 mt-2 mb-n2 btn_location'>
                <button type='button' className='btn-success btn_save_form' onClick={this.selectLocation}>{getMainLabel('select_the_location', this.context)}</button>
            </div>
        </div>
        this.setState({ locationModal: <Modal modalTitle={title} modalSize={60} modalContent={modalContent} closeModal={() => this.closeLocationSelectionModal(true)} /> })
    }

    closeLocationSelectionModal = resetState => {
        this.setState({ locationModal: undefined })
        if (resetState) {
            store.dispatch({ type: 'RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA' })
        }
    }

    selectLocation = () => {
        const { locationObjId } = this.props
        let selectedLocationName = ''
        const stateInput = document.getElementById('root_location.info_LEVEL_1')
        const regionInput = document.getElementById('root_location.info_LEVEL_2')
        const municInput = document.getElementById('root_location.info_LEVEL_3')
        const communInput = document.getElementById('root_location.info_LEVEL_4')

        if (stateInput.value && !regionInput.value && !municInput && !communInput) {
            const selectedIndex = stateInput.selectedIndex
            selectedLocationName = stateInput.options[selectedIndex].text
        }

        if (regionInput.value && !municInput.value && !communInput) {
            const selectedIndex = regionInput.selectedIndex
            selectedLocationName = regionInput.options[selectedIndex].text
        }
        if (municInput && municInput.value && !communInput.value) {
            const selectedIndex = municInput.selectedIndex
            selectedLocationName = municInput.options[selectedIndex].text
        }
        if (communInput && communInput.value) {
            const selectedIndex = communInput.selectedIndex
            selectedLocationName = communInput.options[selectedIndex].text
        }

        if (selectedLocationName && locationObjId) {
            this.setState({ locationObjId, locationName: selectedLocationName })
            this.closeLocationSelectionModal(false)
        }

    }

    onChange = e => this.setState({ [e.target.name]: e.target.value })

    onTypeChange = e => {
        this.setState({ [e.target.name]: e.target.value, specific: '' })
        this.getDependentDropdown(e.target.value)
    }

    handleSearchByTheEnterKey = e => {
        if (e.keyCode === 13) {
            e.preventDefault()
            this.handleSearch()
        }
    }

    handleSearch = () => {
        const { session } = this.props
        const { name, dateFrom, dateTo, locationObjId, type, specific, tableName } = this.state
        store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
        if (!name && !dateFrom && !dateTo && !locationObjId && (!type || strcmp(type, '0')) && (!specific || strcmp(specific, '0'))) {
            return
        } else {
            const data = new URLSearchParams()
            if (name) {
                data.append('NAME', name)
            }
            if (type && !strcmp(type, '0')) {
                data.append('TYPE', type)
            }
            if (locationObjId) {
                data.append('LOCATION_OBJ_ID', Number(locationObjId))
            }
            if (dateFrom || dateTo) {
                if (dateFrom && dateTo) {
                    data.append('DATE_FROM', dateFrom)
                    data.append('DATE_TO', dateTo)
                } else {
                    const labelCode = dateFrom ? 'date_to' : 'date_from'
                    alertUser(true, 'info', getMainLabel(`enter_the_${labelCode}`, this.context))
                    return
                }
            }
            if (specific && !strcmp(specific, '0')) {
                data.append('TYPE_CODELIST', specific)
            }
            data.append('TABLE_NAME', 'DISASTER')
            const url = `${window.server}/WsPdna/getDisasterClaimsWithMultipleFiltersOrgUnit/${session}`
            const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
            axios(reqConfig).then(res => {
                if (res.data) {
                    if (res.data.type && strcmp(res.data.type, 'error')) {
                        if (strcmp(res.data.title, 'Invalid session')) {
                            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, this.context)
                        } else {
                            handleErrorResponse(res.data, this.context)
                            this.showDisasterTypeInitialGrid(this.state.controlRemoveBtn)
                        }
                    } else {
                        ComponentManager.cleanComponentReducerState(`${tableName}_GRID`)
                        const gridConfig = `/WsPdna/getTableFieldListCustom/${session}/${tableName}/0`
                        const gridId = `${tableName}_GRID`
                        const grid =
                            <ExportableGrid
                                className='disasters-grid'
                                gridType='SEARCH_GRID_DATA'
                                key={gridId}
                                id={gridId}
                                configTableName={gridConfig}
                                dataTableName={res.data}
                                onSelectChangeFunct={this.handleRowSelection}
                                minHeight={200}
                                floatDownloadBtnsToRight
                                customSelectedRowStyle={selectedRowStyle}
                                customToolbarDescription={getMainLabel('saved_disasters', this.context)}
                                onRowClickFunct={this.onDisasterTypeRowClick}

                            />
                        this.setState({ grid: undefined }, () => this.setState({ grid }))
                    }
                }
            }).catch(err => {
                const { response } = err
                handleErrorResponse(response, this.context)
                this.showDisasterTypeInitialGrid(this.state.controlRemoveBtn)
            })
        }
        ComponentManager.setStateForComponent(`${tableName}_GRID`, null, {
            onRowClickFunct: this.onDisasterTypeRowClick,
        })
    }

    reloadGrid = () => {
        const { tableName } = this.state
        GridManager.reloadGridData(`${tableName}_GRID`)
        ComponentManager.setStateForComponent(`${tableName}_GRID`, 'selectedIndexes', [])
        store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[], `${tableName}_GRID`] })
    }

    onDisasterTypeRowClick = (id, idx, row) => {
        const { tableName } = this.state
        this.props.closeSearchDisaster();
        const disasterObjId = row[`${tableName}.OBJECT_ID`]
        objId = row[`${tableName}.OBJECT_ID`]
        store.dispatch({ type: 'GOT_THE_DISASTER__OBJ_ID', payload: disasterObjId })
        ComponentManager.setStateForComponent(id, 'selectedIndexes', [idx])
        store.dispatch({ type: 'UPDATE_SELECTED_GRID_ROWS', payload: [[row], id] })

    }

    render() {
        const { loading, grid, locationModal } = this.state
        return <div id='container' className='height-90-percent dal-details-parent'>
            <div id='bottom-container' className='entity-form-and-grid-container mt-1 mx-5'>
                <div className={`searchGridHolder-sm main-search-container `}>
                    <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2 main-search-container-form'>{this.generateSearchForm()}</div>
                    <div className='col-md-12 mt-n2 mb-2 main-search-container-grid'>{grid}</div>
                </div>
            </div>
            {locationModal}
            {loading && <Loading />}
        </div >
    }
}

SearchByDisaster.contextTypes = {
    intl: PropTypes.object.isRequired
}

SearchByDisaster.propTypes = {
    session: PropTypes.string,
    selectedGridRows: PropTypes.array,
    disasterTypeCodeList: PropTypes.object,
    locationObjId: PropTypes.string,
    secondaryModalIsActive: PropTypes.bool,
    weAreRegisteringAClaimFromDisasterManagement: PropTypes.bool,
    disasterCoordinates: PropTypes.array,
    rootLocation: PropTypes.object
}

const mapStateToProps = state => ({
    session: state.security.svSession,
    selectedGridRows: state.selectedGridRows.selectedGridRows,
    disasterTypeCodeList: state.codes.codeList,
    locationObjId: state.additionalDependentDropdownData.additionalData,
    secondaryModalIsActive: state.modal.secondaryModalIsActive,
    weAreRegisteringAClaimFromDisasterManagement: state.disasterClaimForm.weAreRegisteringAClaimFromDisasterManagement,
    disasterCoordinates: state.coordinates.disasterClaimCoordinates,
    rootLocation: state.rootLocation.location
})

export default connect(mapStateToProps)(SearchByDisaster)
