import {
    React, PropTypes, ComponentManager, GridManager, axios, connect, elements, ExportableGrid, Loading
} from 'perun-core'
const { ReactBootstrap, alertUser } = elements
const { Modal } = ReactBootstrap
const { useState, useEffect } = React
import { getMainLabel } from '../../../helpers/labels'
import { selectedRowStyle } from '../../../config/config'
import { strcmp } from '../../../helpers/utils'
import { handleErrorResponse } from '../../../helpers/handleErrorResponse'
const Groups = (props, context) => {
    const [show, setShow] = useState(false)
    const [loading, setLoading] = useState(false)
    useEffect(() => {
        if (show) {
            if (document.querySelector('.pdna-double-modal')) {
                const modalBackdrops = document.querySelectorAll('.modal-backdrop');
                if (modalBackdrops.length > 1) {
                    modalBackdrops[1].style.opacity = '0';
                }
            }
        }
    }, [show])

    useEffect(() => {
        return () => {
            ComponentManager.cleanComponentReducerState('SVAROG_PER_USER_GROUPS')
        }
    }, [])

    const onUserGroupRowClick = (id, idx, row) => {
        alertUser(true, 'warning', getMainLabel('add_user_to_user_group_prompt', context) + '?', null,
            () => addUserToGroup(row[`SVAROG_USER_GROUPS.OBJECT_ID`]), () => {
                ComponentManager.setStateForComponent(id, null, { rowClicked: undefined })
            }, true, getMainLabel('yes', context), getMainLabel('no', context)
        )
    }

    const addUserToGroup = (userGroupObjId) => {
        setLoading(true)
        const verbPath = `ReactElements/linkObjects/${props.svSession}/${props.clickedUser}/SVAROG_USERS/${userGroupObjId}/SVAROG_USER_GROUPS/USER_GROUP`
        const url = `${window.server}/${verbPath}`
        const reqConfig = { method: 'post', url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
        axios(reqConfig).then(res => {
            if (res.data) {
                if (res.data.type && strcmp(res.data.type, 'error')) {
                    alertUser(true, 'error', res.data.title, res.data.message, () => ComponentManager.setStateForComponent(`SVAROG_USERS_FORM`, null, { saveExecuted: false }))
                } else {
                    alertUser(true, res.data.type.toLowerCase(), res.data.title)
                    GridManager.reloadGridData('SVAROG_PER_USER_GROUPS')
                    setShow(false)
                }
            }
            setLoading(false)
        }).catch(err => {
            setLoading(false)
            handleErrorResponse(err, context)
            ComponentManager.setStateForComponent(`SVAROG_USERS_FORM`, null, { saveExecuted: false })
        })
    }

    return (
        <>
            {loading && <Loading />}
            <ExportableGrid
                toggleCustomButton
                customButton={() => setShow(true)}
                customButtonLabel={getMainLabel('add_to_group', context)}
                gridType='READ_URL'
                key={'SVAROG_PER_USER_GROUPS'}
                id={'SVAROG_PER_USER_GROUPS'}
                configTableName={`/WsPdna/getTableFieldListCustom/${props.svSession}/SVAROG_USER_GROUPS/0`}
                dataTableName={`/ReactElements/getObjectByLink/${props.svSession}/${props.clickedUser}/SVAROG_USER_GROUPS/USER_GROUP/1000`}
                onRowClickFunct={() => { return false }}
                minHeight={500}
                floatDownloadBtnsToRight
            />

            {show && <Modal className={`pdna-modal pdna-double-modal`} show={show} onHide={() => {
                setShow(!show)
                ComponentManager.cleanComponentReducerState('SVAROG_USER_GROUPS')
            }}>
                <Modal.Header className={'pdna-modal-header'} closeButton>
                    <Modal.Title>
                        {getMainLabel('select_a_user_group', context)}
                    </Modal.Title>
                </Modal.Header>
                <Modal.Body className={`pdna-modal-body dal-indicators-modal-body`}>
                    <ExportableGrid
                        gridType='READ_URL'
                        key={'SVAROG_USERS_FORM'}
                        id={'SVAROG_USERS_FORM'}
                        configTableName={`/ReactElements/getTableFieldList/${props.svSession}/SVAROG_USER_GROUPS`}
                        dataTableName={`/ReactElements/getTableData/${props.svSession}/SVAROG_USER_GROUPS/0`}
                        onRowClickFunct={(id, idx, row) => onUserGroupRowClick(id, idx, row, props.clickedUser)}
                        minHeight={500}
                        customSelectedRowStyle={selectedRowStyle}
                        floatDownloadBtnsToRight
                    />
                </Modal.Body>
                <Modal.Footer className={'pdna-modal-footer'} />
            </Modal >}
        </>
    )
}

Groups.contextTypes = {
    intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
    svSession: state.security.svSession,
})

export default connect(mapStateToProps)(Groups)