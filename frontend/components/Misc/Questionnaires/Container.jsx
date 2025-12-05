import { React, PropTypes } from 'perun-core'
import { format } from 'date-fns'
import { getTableLabel } from '../../../helpers/labels'
import style from './Questionnaires.module.css'

const Container = ({ questionnaires, onClick, labelBasePath, context }) => {
  const generateDataContainer = () => {
    return questionnaires.map(qnr => (
      <li key={qnr.OBJECT_ID} id={`questionnaire-${qnr.OBJECT_ID}`} className='list-group-item d-flex'>
        <div className='questionnaire-left-container d-flex flex-column justify-content-center'>
          <div className='questionnaire-left-primary-info d-flex'>
            <span>{getTableLabel(labelBasePath, 'title', context)}:
              <strong className='ml-1'
                {...qnr.NUMBER_OF_QUESTIONS > 0 && {
                  className: `ml-1 ${style['has-questions']}`,
                  onClick: () => onClick(qnr.OBJECT_ID, qnr.QUESTIONNAIRE_TITLE, qnr.LABEL_CODE)
                }}
              >{qnr.QUESTIONNAIRE_TITLE}
              </strong>
            </span>
            {qnr.NUMBER_OF_QUESTIONS === 0 && <div className='ml-1 questionnaire-has-no-questions'>
              <span className='badge badge-pill badge-danger'>{getTableLabel(labelBasePath, 'cannot_be_previewed', context)}</span>
            </div>}
          </div>
          <div className='questionnaire-left-secondary-info'>
            {qnr.DT_INSERT && <Fragment>
              <span>
                {getTableLabel(labelBasePath, 'created_on', context)}{' '}
                <strong title={format(new Date(qnr.DT_INSERT), 'P')}>{format(new Date(qnr.DT_INSERT), 'do MMMM yyyy')}</strong>
              </span>
              <span className='ml-1'>
                {getTableLabel(labelBasePath, 'created_at', context)}{' '}
                <strong title={format(new Date(qnr.DT_INSERT), 'pppp')}>{format(new Date(qnr.DT_INSERT), 'kk:mm')}</strong>
              </span>
            </Fragment>}
            {qnr.QUESTIONNAIRE_CREATOR && <span className='ml-1'>
              {getTableLabel(labelBasePath, 'created_by', context)}{' '}
              <strong>{qnr.QUESTIONNAIRE_CREATOR}</strong>
            </span>}
          </div>
        </div>
        <div className='questionnaire-right-container ml-auto'>
          <div className='questionnaire-right-primary-info'>
            <span className={`badge badge-pill ${style['badge-green']}`}>{getTableLabel(labelBasePath, 'num_of_questions', context)}: {qnr.NUMBER_OF_QUESTIONS}</span>
          </div>
          <div className='questionnaire-right-secondary-info'>
            <span className={`badge badge-pill ${style['badge-green']}`}>{getTableLabel(labelBasePath, 'type', context)}: {qnr.QUESTIONNAIRE_TYPE}</span>
          </div>
          <div className='questionnaire-right-tertiary-info'>
            <span className={`badge badge-pill ${style['badge-green']}`}>{getTableLabel(labelBasePath, 'completed', context)}: {qnr.NUMBER_COMPLETED_INSTANCES}</span>
          </div>
        </div>
      </li>
    ))
  }

  return generateDataContainer()
}

Container.propTypes = {
  questionnaires: PropTypes.array,
  onClick: PropTypes.func,
  labelBasePath: PropTypes.string,
  context: PropTypes.object
}

export default Container
