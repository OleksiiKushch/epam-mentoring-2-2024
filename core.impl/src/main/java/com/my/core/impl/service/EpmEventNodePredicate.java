package com.my.core.impl.service;

import com.day.cq.commons.predicate.AbstractNodePredicate;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.commons.collections.Predicate;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;

import javax.jcr.Node;
import javax.jcr.RepositoryException;

/**
 * Use to filter only nodes where `jcr:primaryType` is `epm:event` in the pathbrowser.
 */
@Component (
        immediate = true,
        service = Predicate.class,
        property = {
                Constants.SERVICE_DESCRIPTION + GeneralConstants.EQUALS +
                        "Predicate for nodes where `jcr:primaryType` is `epm:event`.",
                GeneralConstants.PREDICATE_NAME_PROPERTY + GeneralConstants.EQUALS + EventsConstants.EPM_EVENT_NODE_PREDICATE
        }
)
public class EpmEventNodePredicate extends AbstractNodePredicate implements Predicate {

    @Override
    public boolean evaluate(Node node) throws RepositoryException {
        return isEpmEventNode(node);
    }

    private boolean isEpmEventNode(Node node) throws RepositoryException {
        return node.getPrimaryNodeType().isNodeType(EventsConstants.EPM_EVENT);
    }

}
