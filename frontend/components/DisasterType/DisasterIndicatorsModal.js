import {
    React,
    connect,
    elements,
    PropTypes,
    axios,
    Loading,
} from "perun-core";
const { useState, useEffect } = React;
const { ReactBootstrap, alertUser } = elements;
const { Modal } = ReactBootstrap;
import { handleErrorResponse } from '../../helpers/handleErrorResponse';
import { getMainLabel } from '../../helpers/labels';
import icons from '../../svg/icons';

const DisasterIndicatorsModal = (props, context) => {
    const [calcArr, setCalcArr] = useState(null)
    const [activeCalc, setActiveCalc] = useState('')
    const [filterBtns, setFilterBtns] = useState(null)
    const [activeAllBtn, setActiveAllBtn] = useState(false)
    const [showCalc, setShowCalc] = useState(true)
    const [validatedIndicators, setValidated] = useState(undefined)
    const [loading, setLoading] = useState(false)

    useEffect(() => {
        getDetails()
    }, [])

    const getDetails = () => {
        setLoading(true)
        const disasterObjId = props.selectedGridRows[0][`${props.tableName}.OBJECT_ID`]
        const verbPath = `WsPdna/getExistingIndicatorValuations/${props.svSession}/${disasterObjId}`
        const url = `${window.server}/${verbPath}`
        axios.get(url).then(res => {
            if (res.data) {
                if (res.data.data && Array.isArray(res.data.data)) {
                    setCalcArr(res.data.data)
                }
            }
            setLoading(false)
        }).catch(err => {
            setLoading(false)
            const { response } = err
            handleErrorResponse(response, context)
        })
    }

    const getFilters = (calcNumber) => {
        setFilterBtns(undefined)
        setActiveAllBtn(false)
        setValidated(undefined)
        setLoading(true)
        let tempArr = []
        let verbPath = `WsPdna/getEligibleSubsectors/${props.svSession}/${calcNumber}`
        const url = `${window.server}/${verbPath}`
        axios.get(url).then(res => {
            if (res.data) {
                if (res.data.data && Array.isArray(res.data.data)) {
                    res.data.data.map((data => {
                        let obj = { [`${data['PROCEED']}`]: false }
                        tempArr.push(obj)
                    }))
                    setFilterBtns(tempArr)
                }
            }
            setLoading(false)
        }).catch(err => {
            setLoading(false)
            const { response } = err
            handleErrorResponse(response, context)
        })
    }

    const toggleActiveFilter = (filterName, index) => {
        let tempArray = JSON.parse(JSON.stringify(filterBtns))
        tempArray[index][`${filterName}`] = !tempArray[index][`${filterName}`]
        setFilterBtns(tempArray)
    }

    const activeAll = () => {
        setActiveAllBtn(!activeAllBtn) //false
        let tempArray = JSON.parse(JSON.stringify(filterBtns))

        tempArray.map((item, index) => {
            tempArray[index][`${Object.keys(item)[0]}`] = !activeAllBtn
        })
        setFilterBtns(tempArray)
    }

    const submitFilters = () => {
        setLoading(true)
        const data = new URLSearchParams()
        filterBtns.map((item) => {
            data.append(`${Object.keys(item)[0].replace(' ', '_').toUpperCase()}`, Object.values(item)[0])
        })
        data.append('CALC_NUMBER', activeCalc)
        let url = `${window.server}/WsPdna/getIndicatorsWithMultipleFilters/${props.svSession}`
        axios({ method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }).then(res => {
            if (res.data.type?.toLowerCase() === 'error') {
                setLoading(false)
                alertUser(true, 'error', res.data.title || '', res.data.message || '')
            } else {
                setValidated(res.data.data)
                setShowCalc(false)
                setLoading(false)
            }
        }).catch(err => {
            setLoading(false)
            const { response } = err
            handleErrorResponse(response, context)
        })
    }

    const getNewCalcs = () => {
        setLoading(true)
        const disasterObjId = props.selectedGridRows[0][`${props.tableName}.OBJECT_ID`]
        const url = `${window.server}/WsPdna/valuateIndicators/${props.svSession}/${disasterObjId}`
        axios.get(url).then(res => {
            setLoading(false)
            const resType = res.data.type?.toLowerCase() || 'info'
            alertUser(true, resType, res.data.title || '', res.data.message || '')
            if (resType === 'success') {
                getDetails()
            }
        }).catch(err => {
            setLoading(false)
            const { response } = err
            handleErrorResponse(response, context)
        })
    }

    const printFunc = (item, fileType) => {
        let url = window.server + `/WsPdna/generateIndicatorsReport/${props.svSession}/${item}/dl_indicators/${fileType}`
        window.open(url, '_blank');
    }
    return (
        <>
            {loading && <Loading />}
            <Modal className={`pdna-modal dal-indicators-modal ${!showCalc && 'dal-validated-modal'}`} show={props.show} onHide={() => props.setShow()}>
                <Modal.Header className={'pdna-modal-header'} closeButton>
                    <Modal.Title>
                        {!showCalc && <button className='dal-validated-back' onClick={() => setShowCalc(true)}>{'<'} {getMainLabel('back', context)}</button>}
                        {getMainLabel('dlindicators', context)}
                    </Modal.Title>
                </Modal.Header>
                <Modal.Body className={`pdna-modal-body dal-indicators-modal-body`}>
                    <div className='dal-reevaluate-btn-container'>
                        <button className='dal-reevaluate-btn btn-success btn_save_form' onClick={() => getNewCalcs()}>{getMainLabel('reevaluate', context)}</button>
                    </div>
                    {/* SHOW CALC */}
                    {showCalc && <>
                        {calcArr && calcArr?.length > 0 ?
                            <div className={'dal-parent-container'}>
                                <div className='dal-calc-header'> <p>{getMainLabel('dlindicators_date', context)} </p>
                                    <p>{getMainLabel('dlindicators_calc', context)} </p></div>
                                {calcArr.map((item, index) => (
                                    <><div className={`dal-indicators ${activeCalc === item['calc_number'] && 'dal-indicators-active'}`} onClick={() => {
                                        if (activeCalc !== item['calc_number']) {
                                            setActiveCalc(item['calc_number']);
                                            getFilters(item['calc_number']);
                                        } else {
                                            setActiveCalc('');
                                            setFilterBtns(undefined)
                                            setActiveAllBtn(false)
                                            setValidated(undefined)
                                        }
                                    }}>
                                        <p>{index + 1}. {item.date}</p>
                                        <p> {item['calc_number']}</p>
                                    </div>
                                        <div>
                                            {activeCalc === item['calc_number'] && filterBtns && filterBtns?.length > 0 &&
                                                <div className={'dal-indicators-btn-container'}>
                                                    {filterBtns.map((item, index) => (
                                                        <div className={`dal-indicator-btn ${Object.values(item)[0] && 'dal-indicator-btn-active'}`} onClick={() => toggleActiveFilter(Object.keys(item)[0], index)} >
                                                            <p>{getMainLabel(Object.keys(item)[0].toLocaleLowerCase(), context)}</p>
                                                        </div>
                                                    ))}
                                                    <div className={`dal-indicator-btn ${activeAllBtn && 'dal-indicator-btn-active'}`} onClick={() => activeAll()} >
                                                        <p>{getMainLabel('all', context)}</p>
                                                    </div>
                                                </div>
                                            }
                                            {activeCalc === item['calc_number'] && filterBtns && filterBtns?.length > 0 && <div className='dal-indicators-submit'>
                                                <div>
                                                    <button className='btn-success btn_save_form dal-print-btn' onClick={() => printFunc(item['calc_number'], 'PDF')}>{icons.print} {getMainLabel('report.pdf', context)} </button>
                                                    <button className='btn-success btn_save_form dal-print-btn' onClick={() => printFunc(item['calc_number'], 'XLS')}>{icons.print} {getMainLabel('report.xls', context)} </button>
                                                </div>
                                                <button className='btn-success btn_save_form' onClick={() => submitFilters()}>{getMainLabel('preview_indicators', context)}</button></div>}
                                        </div>


                                    </>
                                ))}
                            </div> : <div className='dal-details-no-data'><p>{getMainLabel('no_data_found_indicator', context)}</p></div>
                        }
                    </>}
                    {/* SHOW VALIDEATED INDICATORS */}
                    <>
                        {!showCalc && <div className='dal-validated-container'>
                            {validatedIndicators && validatedIndicators?.length > 0 &&
                                validatedIndicators.map(item => (
                                    Object.entries(item).map(([key, value]) => (
                                        <>
                                            {Object.keys(value).length !== 0 && <h3 className='dal-validated-title'>
                                                {getMainLabel(key, context)}
                                            </h3>}
                                            {Object.entries(value).map(([keyli, valueli], index) => (
                                                <div className='dal-validated-item'>
                                                    <p>{index + 1} </p>
                                                    <p> {keyli}: </p>
                                                    <p className='dal-validated-values'>{valueli}</p>
                                                </div>
                                            ))}
                                        </>
                                    ))
                                ))}

                        </div>}
                    </>
                </Modal.Body>
                <Modal.Footer className={'pdna-modal-footer'} />
            </Modal >
        </>
    );
};

const mapStateToProps = (state) => ({
    svSession: state.security.svSession,
    selectedGridRows: state.selectedGridRows.selectedGridRows,
    locale: state.intl.locale,
    currency: state.currency.currentCurrency
});
DisasterIndicatorsModal.contextTypes = {
    intl: PropTypes.object.isRequired,
};

export default connect(mapStateToProps)(DisasterIndicatorsModal);
