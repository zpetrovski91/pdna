import {
    React, PropTypes, Loading,
    axios, connect, Modal, elements, redux
} from 'perun-core'
const { alertUser } = elements
const { store } = redux
import { SearchModal } from '../../containers'
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { jsonToURI, downloadFile } from '../../helpers/utils'
import transformTheIdScreen from '../../helpers/ui/idScreen'
import ReportsDependentDropdown from './ReportsDependentDropdown'
import getCodeList from '../../helpers/getCodeList'

const currentYear = new Date().getFullYear();
const years = [];
for (let year = currentYear - 5; year <= currentYear + 5; year++) {
    years.push(year.toString());
}
class GeneralReports extends React.Component {
    constructor(props) {
        super(props)
        this.state = {
            loading: false,
            grid: undefined,
            gridId: '',
            secondaryTableName: 'DAL',
            quaternaryTableName: 'DISASTER',
            disasterName: '',
            disasterObjId: '',
            years: years,
            selectedYear: '',
            disasterSearchModal: undefined,
            locationSearchModal: undefined,
            disLocationObjId: '',
            disLocation: '',
            disLocationNewObjId: '',
            selectedLanguage: undefined,
            reportCodeList: 'SENDAI_REPORT_TYPE',
            selectedCategory: '',
            entityCodeList: 'ENTIRY_REPORT_TYPE',
            selectedEntity: ''
        }
    }

    componentDidMount() {
        transformTheIdScreen('reports_management', this.context)
        if (this.props.selectedSubMenuItem == 'entity_type') {
            getCodeList(this.props.session, this.state.entityCodeList)
        } else {
            getCodeList(this.props.session, this.state.reportCodeList)
        }
    }
    componentWillUnmount() {
        store.dispatch({ type: 'RESET_THE_CODE_LIST' })
    }

    displayAllCalculations = () => {
        this.setState({
            disasterName: '',
            disasterObjId: '',
            selectedYear: '',
        })

    }

    onChange = e => this.setState({ [e.target.name]: e.target.value })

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
        const disLocationObjId = row[`${quaternaryTableName}.LOCATION_OBJ_ID`]
        this.setState({ disasterName, disasterObjId, disLocationObjId })
        this.closeDisasterSearchModal()
    }

    generateSearchForm = () => {
        const {
            disasterName, years, selectedYear,
            secondaryTableName, quaternaryTableName, selectedCategory, selectedEntity
        } = this.state

        const { reportCodeList } = this.props

        return <div id='search-form' className={'form-sm'}>
            <div id='search-values' className={'values-container-secondary-sm'}>
                {this.props.selectedSubMenuItem !== 'label_translations' && this.props.selectedSubMenuItem !== 'entity_type' && (
                    <>
                        <div id="report-code-list" className='mr-2'>
                            <label htmlFor='selectedCategory' className={`control-label input-label-sm`}>
                                {getMainLabel('report_type', this.context)}
                            </label>
                            <select
                                id='selectedCategory'
                                name='selectedCategory'
                                className='form-control no-border-radius'
                                onChange={this.onChange}
                                value={selectedCategory}
                            >
                                <option selected value='0'>{getMainLabel('select_report_type', this.context)}</option>
                                {reportCodeList && Object.keys(reportCodeList).map((key, index) => (
                                    <option key={key} value={key}>{Object.values(reportCodeList)[index]}</option>
                                ))}
                            </select>
                        </div>
                        <div id='year-search-input' className='mr-2'>
                            <label htmlFor='selectedYear' className={`control-label input-label-sm`}>
                                {getTableLabel(secondaryTableName.toLowerCase(), 'year', this.context)}
                            </label>
                            <select id='selectedYear' name='selectedYear' className='form-control no-border-radius'
                                onChange={this.onChange} value={selectedYear}
                            ><option selected value=''>{getMainLabel('select_a_year', this.context)}</option>
                                {years && years.map(year => <option key={year} value={year}>{year}</option>)}
                            </select>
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
                        <div id='location' className='mr-2'>
                            <label htmlFor='selectedYear' className={`control-label input-label-sm`}>
                                {getMainLabel('location', this.context)}
                            </label>
                            <input type='text' readOnly name='disasterName' id='disasterName' className={`form-control no-border-radius clickable-input-sm`}
                                placeholder={getMainLabel('location', this.context)} title={getMainLabel('click_to_search_for_a_location', this.context)}
                                value={this.state.disLocation} onChange={this.onChange} onClick={this.displayLocationSearchModal}
                            />
                        </div>
                        <div id="language-search-input" class="mr-0">
                            <label for="selectedLanguage" className={`control-label input-label-sm`}> {getMainLabel('language', this.context)}</label>
                            <select onChange={this.onChange} id="selectedLanguage" name="selectedLanguage" class="form-control no-border-radius">
                                <option value="">{getMainLabel('select_a_language', this.context)}</option>
                                <option value="en_US">English</option>
                                <option value="ky_KY">Kyrgyz</option>
                                <option value="ru_RU">Russian</option>
                            </select>
                        </div>
                    </>
                )}

                {this.props.selectedSubMenuItem === 'entity_type' && (
                    <>
                        <div id="report-code-list" className='mr-2'>
                            <label htmlFor='selectedEntity' className={`control-label input-label-sm`}>
                                {getMainLabel('entity_type', this.context)}
                            </label>
                            <select
                                id='selectedEntity'
                                name='selectedEntity'
                                className='form-control no-border-radius'
                                onChange={this.onChange}
                                value={selectedEntity}
                            >
                                <option selected value='0'>{getMainLabel('select_entity_type', this.context)}</option>
                                {reportCodeList && Object.keys(reportCodeList).map((key, index) => (
                                    <option key={key} value={key}>{Object.values(reportCodeList)[index]}</option>
                                ))}
                            </select>
                        </div>
                        <div id="language-search-input" class="mr-0">
                            <label for="selectedLanguage" className={`control-label input-label-sm`}> {getMainLabel('language', this.context)}</label>
                            <select onChange={this.onChange} id="selectedLanguage" name="selectedLanguage" class="form-control no-border-radius">
                                <option value="">{getMainLabel('select_a_language', this.context)}</option>
                                <option value="en_US">English</option>
                                <option value="ky_KY">Kyrgyz</option>
                                <option value="ru_RU">Russian</option>
                            </select>
                        </div>
                    </>
                 
                )}
                <div id='display-all-button-container'>
                    {this.props.selectedSubMenuItem === 'label_translations' ? (
                        <button id='generateXls' className={`button-secondary-sm no-border-radius no-border w-auto`} onClick={() => this.handleReport('XLS')}>
                            {getMainLabel('generate_report_xls', this.context)}
                        </button>
                    ) : (
                        <>
                            <button id='displayAll' className={`button-secondary-sm no-border-radius no-border w-auto`} onClick={() => this.handleReport('XLS')}>
                                {getMainLabel('generate_report_xls', this.context)}
                            </button>
                            <button id='displayAll' className={`button-secondary-sm no-border-radius no-border w-auto`} onClick={() => this.handleReport('PDF')}>
                                {getMainLabel('generate_report_pdf', this.context)}
                            </button>
                        </>
                    )}
                </div>
            </div>
        </div>
    }

    handleReport = (output) => {
        const { selectedSubMenuItem } = this.props;
        const { selectedYear, selectedLanguage, disasterObjId, disLocationNewObjId, selectedCategory, selectedEntity } = this.state;
        let data = {
            "OUTPUT_TYPE": output
        };

        switch (selectedSubMenuItem) {
            case 'label_translations':
                data.REPORT_NAME = selectedSubMenuItem;
                this.generateReport(data);
                break;
            case 'sendai_type':
                if (!selectedYear) {
                    alertUser(true, 'info', getMainLabel('please_select_year', this.context));
                }
                else if (!selectedCategory) {
                    alertUser(true, 'info', getMainLabel('please_select_type', this.context));
                } else {
                    data.REPORT_NAME = selectedCategory;
                    data.YEAR = selectedYear;
                    data.DISASTER_OBJ_ID = disasterObjId || 0;
                    data.LOCATION_OBJ_ID = disLocationNewObjId || 0;
                    data.LOCALE_CODE = selectedLanguage;
                    this.generateReport(data)
                }
                break;
            case 'entity_type':
                if (!selectedEntity) {
                    alertUser(true, 'info', getMainLabel('please_select_entity_type', this.context));
                } else {
                    data.REPORT_NAME = 'entity_report_main';
                    data.ENTITY_TYPE = selectedEntity
                    data.LOCALE_CODE = selectedLanguage;
                    this.generateReport(data)
                }
                break;
        }
    };
    generateReport = (data) => {
        this.setState({ loading: true });
        const url = `${window.server}/WsPdna/generateReportWithMultipleCriteria/${this.props.session}`;
        const reqConfig = {
            method: 'post',
            data: jsonToURI(data),
            url,
            responseType: 'blob',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        };

        axios(reqConfig).then(res => {
            this.setState({ loading: false });
            if (res) {
                downloadFile(res, this.props.selectedSubMenuItem);
            }
        }).catch(err => {
            console.error(err);
            this.setState({ loading: false });
            const title = err.response?.data?.title || err;
            const msg = err.response?.data?.message || '';
            alertUser(true, 'error', title, msg);
        });
    }

    displayLocationSearchModal = () => {
        if (!this.state.disLocationObjId) {
            alertUser(true, 'info', getMainLabel('please_select_disaster', this.context))
        } else {
            let shouldPrepopulate = false
            const modalTitle = getMainLabel('find_location', this.context)
            const locationDependentDropdownProps = {
                shouldPrepopulate,
                closeModal: this.closeLocationSearchModal,
                disLocationObjId: this.state.disLocationObjId,
                setLocation: this.setLocation
            }
            const modalContent = <ReportsDependentDropdown {...locationDependentDropdownProps} />
            this.setState({
                locationSearchModal: <Modal modalTitle={modalTitle} modalSize={50} modalContent={modalContent} closeModal={this.closeLocationSearchModal} />
            })
        }
    }
    setLocation = (location, locationObj) => {
        this.setState({ disLocation: location })
        this.setState({ disLocationNewObjId: locationObj })
    }

    closeLocationSearchModal = () => {
        this.setState({ locationSearchModal: undefined })
    }

    render() {
        const { grid, disasterSearchModal, loading } = this.state

        return <>
            <div id='reports-top-container' className='mt-4 mx-5 general-reports-con'>
                <div className='report-title'>{getMainLabel(this.props.selectedSubMenuItem, this.context)}</div>
                <div className={`searchGridHolder-sm`}>
                    <div className='col-md-12 d-flex flex-row align-items-center mt-2 mb-2'>{this.generateSearchForm()}</div>
                    <div className='col-md-12 mt-1 mb-2'>{grid}</div>
                </div>
            </div>
            {disasterSearchModal}
            {this.state.locationSearchModal}
            {loading && <Loading />}
        </>
    }
}

GeneralReports.contextTypes = {
    intl: PropTypes.object.isRequired
}

GeneralReports.propTypes = {
    session: PropTypes.string
}

const mapStateToProps = state => ({
    session: state.security.svSession,
    reportCodeList: state.codes.codeList,
})
export default connect(mapStateToProps)(GeneralReports)