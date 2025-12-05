import { React, PropTypes, ComponentManager, GridManager, GenericForm, axios, connect, elements } from 'perun-core'
const { alertUser } = elements
import { handleErrorResponse } from '../../../helpers/handleErrorResponse'
import { strcmp, jsonToURI } from '../../../helpers/utils'

const Edit = (props, context) => {
    const editUser = () => {
        const formData = ComponentManager.getStateForComponent('SVAROG_USERS_FORM_EDIT', 'formTableData');
        const copiedData = Object.assign({}, formData);
        const verbPath = `WsPdna/editUser/${props.svSession}`;
        const url = `${window.server}/${verbPath}`;
        copiedData.PIN = Number(copiedData.PIN);
        const reqConfig = { method: 'post', data: jsonToURI(copiedData), url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } };
        axios(reqConfig).then(res => {
            if (res.data) {
                alertUser(true, res.data?.type?.toLowerCase() || 'info', res.data.title || '', res.data.message || '');
                if (strcmp(res.data?.type, 'success')) {
                    GridManager.reloadGridData('SVAROG_USERS');
                    props.closeModalEdit();
                }
            }
        }).catch(err => {
            handleErrorResponse(err, context);
        });
    }
    const removeUser = () => {
        const verbPath = `WsPdna/deleteUser/${props.svSession}/${props.clickedUser}`;
        const url = `${window.server}/${verbPath}`;
        axios.get(url).then(res => {
            const resType = res.data.type?.toLowerCase() || 'info'
            alertUser(true, resType, res.data.title || '', res.data.message || '')
            GridManager.reloadGridData('SVAROG_USERS');
            props.closeModalEdit();

        }).catch(err => {
            const { response } = err
            handleErrorResponse(response, context)
            props.closeModalEdit();
        })
    }

    return (
        <>
            <GenericForm params='READ_URL'
                key={'SVAROG_USERS_FORM_EDIT'}
                id={'SVAROG_USERS_FORM_EDIT'}
                method={`/WsPdna/getRegisterUserJsonSchema/${props.svSession}/edit`}
                uiSchemaConfigMethod={`/WsPdna/getRegisterUserUiSchema/${props.svSession}`}
                tableFormDataMethod={`/ReactElements/getTableFormData/${props.svSession}/${props.clickedUser}/SVAROG_USERS`}
                addSaveFunction={editUser}
                addDeleteFunction={removeUser}
                hideBtns='close'
            />
        </>
    )
}

Edit.contextTypes = {
    intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
    svSession: state.security.svSession,
})

export default connect(mapStateToProps)(Edit)