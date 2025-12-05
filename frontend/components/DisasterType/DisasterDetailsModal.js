import {
    React,
    connect,
    elements,
    PropTypes,
    axios,
    Loading
} from "perun-core";
const { useState, useEffect } = React;
const { ReactBootstrap, alertUser } = elements;
const { Modal } = ReactBootstrap;
import { formatCurrency } from '../Claim/Calculation/utils';
import { handleErrorResponse } from '../../helpers/handleErrorResponse';
import { getMainLabel } from '../../helpers/labels';

const DisasterDetailsModal = (props, context) => {
    const [array, setArray] = useState([])
    const [loading, setLoading] = useState(false)

    useEffect(() => {
        getDetails()
    }, [props.selectedDetailsType])

    const getDetails = () => {
        setLoading(true)
        const disasterObjId = props.selectedGridRows[0][`${props.tableName}.OBJECT_ID`]
        const verbPath = `WsPdna/getDALCalculationsPer${props.selectedDetailsType}/${props.svSession}/${disasterObjId}`
        const url = `${window.server}/${verbPath}`
        axios.get(url).then(res => {
            setLoading(false)
            if (res.data) {
                if (res.data.data) {
                    const filteredArray = res.data.data.filter(calculation => Object.keys(calculation).length > 0)
                    if (Array.isArray(filteredArray)) {
                        console.log(filteredArray)
                        setArray(filteredArray)
                    } else {
                        alertUser(true, 'info', getMainLabel('no_calculations_found', context))
                    }
                } else {
                    alertUser(true, 'info', getMainLabel('no_calculations_found', context))
                }
            }
        }).catch(err => {
            setLoading(false)
            const { response } = err
            handleErrorResponse(response, context)
        })
    }

    return (
        <>
            {loading && <Loading />}
            <Modal className={'pdna-modal dal-details-modal'} show={props.show} onHide={() => props.setShow()}>
                <Modal.Header className={'pdna-modal-header'} closeButton>
                    <Modal.Title>
                        {getMainLabel(props.selectedDetailsType?.toLowerCase(), context)}
                    </Modal.Title>
                </Modal.Header>
                <Modal.Body className={'pdna-modal-body dal-details-modal-body'}>
                    <div className='white-top-dd'></div>
                    {array.length > 0 ? array.map((el, i) => (
                        <div key={i} className='dal-details-container'>
                            {Object.entries(el).map(([key, value]) => (
                                <div key={key} className='dal-details-cell'>
                                    <div className='dal-details-cell-title'>{
                                        getMainLabel(key, context)
                                    }</div>
                                    <div className='dal-details-cell-container'> {Object.entries(value).map(([keyli, valueli]) => (
                                        <div key={keyli} className='dal-details-cell-list-item'>
                                            <p><strong>{getMainLabel(keyli, context)} :</strong></p><p>{isNaN(valueli) || keyli?.includes('cnt') ? valueli : formatCurrency(props.locale, props.currency, valueli)}</p>
                                        </div>
                                    ))}</div></div>
                            ))}
                        </div>

                    )) : <div className='dal-details-no-data'><p>{getMainLabel('no_data_found_per', context)} : {getMainLabel(props.selectedDetailsType?.toLowerCase(), context)}</p></div>}
                </Modal.Body>
                <Modal.Footer className={'pdna-modal-footer'} />
            </Modal>
        </>
    );
};

const mapStateToProps = (state) => ({
    svSession: state.security.svSession,
    selectedGridRows: state.selectedGridRows.selectedGridRows,
    locale: state.intl.locale,
    currency: state.currency.currentCurrency
    
});
DisasterDetailsModal.contextTypes = {
    intl: PropTypes.object.isRequired,
};

export default connect(mapStateToProps)(DisasterDetailsModal);
