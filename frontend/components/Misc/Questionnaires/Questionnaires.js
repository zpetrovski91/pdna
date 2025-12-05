import { React, PropTypes, ComponentManager, GenericForm, Loading, Modal, elements, axios, connect } from 'perun-core'
const { Fragment, useReducer } = React
import useMount from '../../../helpers/hooks/useMount'
const { alertUser } = elements
import Container from './Container'
import { strcmp, isValidArray, jsonToURI, resetFormSaveState } from '../../../helpers/utils'
import { handleErrorResponse, logOutAfterInvalidSession } from '../../../helpers/handleErrorResponse'
import style from './Questionnaires.module.css'

const Questionnaires = ({ session, objectId, objectTypeId, hashHistory }, context) => {
  const initialState = {
    labelBasePath: 'svform_module', loading: false, questionnaires: [], formModal: null, formId: 'QUESTIONNAIRE_FORM', tableName: 'QUESTIONNAIRE'
  }
  const reducer = (currState, update) => ({ ...currState, ...update })
  const [state, setState] = useReducer(reducer, initialState)
  const { labelBasePath, loading, questionnaires, formModal, formId, tableName } = state

  useMount(() => getQuestionnaires())

  const getQuestionnaires = async () => {
    setState({ loading: true })
    const url = `${window.server}/svform_module/QnrServices/getQuestionnairesByParentTypeId/${session}/${objectTypeId}/${objectId}`
    try {
      const res = await axios.get(url)
      setState({ loading: false })
      if (res.data && isValidArray(res.data, 1)) {
        setState({ questionnaires: res.data })
      }
    } catch (err) {
      setState({ loading: false })
      console.error(err)
    }
  }

  const onSubmit = async url => {
    const formData = ComponentManager.getStateForComponent(formId, 'formTableData')
    const data = jsonToURI(formData, true)
    const reqConfig = { method: 'post', data, url, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
    try {
      const res = await axios(reqConfig)
      if (res.data) {
        if (res.data.type && strcmp(res.data.type, 'error')) {
          if (strcmp(res.data.title, 'Invalid session')) {
            logOutAfterInvalidSession(res.data, res.data.title, session, hashHistory, context)
          } else {
            handleErrorResponse(res.data, context)
            resetFormSaveState(tableName)
          }
        } else {
          alertUser(true, res.data.type.toLowerCase(), res.data.title, null, () => setState({ formModal: null }))
          resetFormSaveState(tableName)
        }
      }
    } catch (err) {
      const { response } = err
      handleErrorResponse(response, context)
      resetFormSaveState(tableName)
    }
  }

  const onClick = (qnrObjectId, title, labelCode) => {
    const urlSaveForm = `${window.server}/svform_module/QnrServices/answerQuestionsInQuestionnaire/${session}/${objectId}/${qnrObjectId}`
    const urlDataForm = `/svform_module/QnrServices/getQuestionsAndAnswersFormData/${session}/${qnrObjectId}/${objectId}`
    const uiSchema = `/svform_module/QnrServices/getCustomQnrUiSchema/${session}/${labelCode}`
    const formMethod = `/svform_module/QnrServices/getCustomQnrJsonSchema/${session}/${labelCode}`
    const form = <GenericForm params='READ_URL' key={formId} id={formId} method={formMethod} uiSchemaConfigMethod={uiSchema} tableFormDataMethod={urlDataForm}
      addSaveFunction={() => onSubmit(urlSaveForm)} hideBtns='closeAndDelete'
    />
    const formModal = <Modal modalTitle={title} modalSize={65} closeModal={() => setState({ formModal: null })} modalContent={form} />
    setState({ formModal })
  }

  const generateDataContainer = () => {
    return <Container questionnaires={questionnaires} onClick={onClick} labelBasePath={labelBasePath} context={context} />
  }

  return <Fragment>
    {loading && <Loading />}
    {isValidArray(questionnaires, 1) && <div className={style.container}>{generateDataContainer()}</div>}
    {formModal}
  </Fragment>
}

Questionnaires.contextTypes = {
  intl: PropTypes.object.isRequired
}

Questionnaires.propTypes = {
  session: PropTypes.string,
  objectId: PropTypes.string,
  objectTypeId: PropTypes.number,
  hashHistory: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession
})

export default connect(mapStateToProps)(Questionnaires)
