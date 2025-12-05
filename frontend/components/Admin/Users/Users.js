import {
    React, PropTypes, ExportableGrid, connect, elements, ComponentManager, axios
} from 'perun-core'
const { useEffect, useState } = React
const { ReactBootstrap, alertUser } = elements
const { Modal } = ReactBootstrap;
import { selectedRowStyle } from '../../../config/config'
import { handleRowSelection, } from '../../../helpers/utils'
import { getMainLabel } from '../../../helpers/labels'
import Register from './Register'
import Groups from './Groups'
import OrgUnits from './OrgUnits'
import Edit from './Edit';

const Users = (props, context) => {

    useEffect(() => {
        return () => {
            ComponentManager.cleanComponentReducerState('SVAROG_USERS');
        }
    }, []);

    const [registerModal, setRegisterModal] = useState(false)
    const [groupsModal, setGroupsModal] = useState(false)
    const [show, setShow] = useState(false)
    const [clickedUser, setClickedUser] = useState(null)
    const [orgModal, setOrgModal] = useState(false)
    const [clickedUserRow, setRow] = useState(undefined)
    const [registerBtn, setRegisterBtn] = useState(false);
    const [editModal, setEditModal] = useState(false)
    const generateUsersGrid = () => {
        const gridId = 'SVAROG_USERS'
        const buttonsArray = [
            {
                name: getMainLabel('org_units_per_user', context),
                action: () => { setShow(true), setOrgModal(true) },
                id: 'display-org-units-per-user-btn',
            },
            {
                name: getMainLabel('user_groups', context),
                action: () => {
                    setShow(true);
                    setGroupsModal(true);
                },
                id: 'display-user-group'
            },
            {
                name: getMainLabel('register_new_user', context),
                action: () => { setRegisterBtn(true), setShow(true), setRegisterModal(true) },
                id: 'display-register-user'
            },
            {
                name: getMainLabel('edit', context),
                action: () => { setShow(true), setEditModal(true) },
                id: 'display-edit-user'
            }

        ]

        const grid = <ExportableGrid
            gridType='READ_URL'
            key={gridId}
            id={gridId}
            configTableName={`/WsPdna/getTableFieldListCustom/${props.svSession}/${gridId}/0`}
            dataTableName={`/ReactElements/getTableData/${props.svSession}/${gridId}/0`}
            onSelectChangeFunct={(selectedRows, gridId) => handleRowSelection(selectedRows, gridId)}
            minHeight={600}
            customSelectedRowStyle={selectedRowStyle}
            buttonsArray={buttonsArray}
            onRowClickFunct={rowClickUser}
            floatDownloadBtnsToRight
        />
        return grid
    }

    const rowClickUser = (id, idx, row) => {
        setClickedUser(row['SVAROG_USERS.OBJECT_ID'])
        setRow(row)

    }

    const closeModalReg = () => {
        setShow(false),
            setRegisterModal(false)
    }
    const closeModalEdit = () => {
        setShow(false),
            setEditModal(false)
    }
    const resetState = () => {
        setShow(!show)
        setRegisterModal(false)
        setGroupsModal(false)
        setOrgModal(false)
        setRegisterBtn(false)
        setEditModal(false)
    };

    return (
        <div className='data-container-secondary p-3'>
            {generateUsersGrid()}
            {show && (registerBtn || clickedUser ? <Modal className={`pdna-modal`} show={show} onHide={() => {
                resetState();
            }} >
                <Modal.Header className={'pdna-modal-header'} closeButton>
                    <Modal.Title>
                        {registerModal && getMainLabel('register_new_user', context)}
                        {groupsModal && getMainLabel('existing_user_group', context)}
                        {orgModal && getMainLabel('org_units_per_user', context)}
                        {editModal && getMainLabel('edit_user', context)}
                    </Modal.Title>
                </Modal.Header>
                <Modal.Body className={`pdna-modal-body dal-indicators-modal-body`}>
                    {registerModal && <Register closeModalReg={closeModalReg} />}
                    {groupsModal && <Groups clickedUser={clickedUser} />}
                    {orgModal && <OrgUnits clickedUser={clickedUser} clickedUserRow={clickedUserRow} />}
                    {editModal && <Edit clickedUser={clickedUser} closeModalEdit={closeModalEdit} />}
                </Modal.Body>
                <Modal.Footer className={'pdna-modal-footer'} />
            </Modal > : alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', context), '', () => {
                resetState()
            }, () => { resetState(); }
            ))}
        </div>
    )
}

Users.contextTypes = {
    intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
    svSession: state.security.svSession,
    selectedGridRows: state.selectedGridRows.selectedGridRows,
})
export default connect(mapStateToProps)(Users)