import { React, PropTypes, ComponentManager, GridManager, GenericForm, md5, axios, connect, elements } from 'perun-core'
const { alertUser } = elements
import RegisterUserFormWrapper from '../../../containers/FormWrappers/RegisterUserFormWrapper'
import { handleErrorResponse } from '../../../helpers/handleErrorResponse'
import { strcmp, jsonToURI, resetFormSaveState } from '../../../helpers/utils'

const Register = (props, context) => {
  const resetRegisterUserSaveState = () => resetFormSaveState('SVAROG_USERS')

  const registerUser = () => {
    const formData = ComponentManager.getStateForComponent('SVAROG_USERS_FORM', 'formTableData')
    const copiedData = Object.assign({}, formData)
    // Before submitting the formData, hash the passwords using the md5 library
    copiedData.PASSWORD_HASH = md5(copiedData.PASSWORD_HASH)
    copiedData.CONFIRM_PASSWORD_HASH = md5(copiedData.CONFIRM_PASSWORD_HASH)
    const verbPath = `WsPdna/createUserFromAdmConsole/${props.svSession}`
    const url = `${window.server}/${verbPath}`
    const reqConfig = { method: 'post', data: jsonToURI(copiedData), url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    axios(reqConfig).then(res => {
      if (res.data) {
        alertUser(true, res.data?.type?.toLowerCase() || 'info', res.data.title || '', res.data.message || '', () => resetRegisterUserSaveState())
        if (strcmp(res.data?.type, 'success')) {
          GridManager.reloadGridData('SVAROG_USERS')
          props.closeModalReg()
        }
      }
    }).catch(err => {
      handleErrorResponse(err, context)
      resetRegisterUserSaveState()
    })
  }

  return (
    <>
      <GenericForm params='READ_URL'
        key={'SVAROG_USERS_FORM'}
        id={'SVAROG_USERS_FORM'}
        method={`/WsPdna/getRegisterUserJsonSchema/${props.svSession}/register`}
        uiSchemaConfigMethod={`/WsPdna/getRegisterUserUiSchema/${props.svSession}`}
        tableFormDataMethod={`/ReactElements/getTableFormData/${props.svSession}/0/SVAROG_USERS`}
        addSaveFunction={registerUser}
        inputWrapper={RegisterUserFormWrapper}
        hideBtns='closeAndDelete'
        className='register-new-user-form'
      />
    </>
  )
}

Register.contextTypes = {
  intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
  svSession: state.security.svSession,
})

export default connect(mapStateToProps)(Register)
