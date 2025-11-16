package com.mycompany.bean;

import com.mycompany.model.Result;
import com.mycompany.util.HibernateUtil;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Iterator;


@Named
@SessionScoped
public class DataBean implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(DataBean.class.getName());
    private Double x = 0.0;
    private Double y = 0.0;
    private Double r = 1.0;

    private List<Result> results = Collections.emptyList();

    private transient boolean skipCoordinateValidation = false;
    private transient boolean isInitialized = false;


    public DataBean() {
        this.r = 1.0;
    }

    public String ensureInitialized() {
        if (!isInitialized) {
            loadResultsFromDb();
            isInitialized = true;
        }
        return null;
    }


    public void loadResultsFromDb() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            this.results = session.createQuery("from Result order by attemptTime desc", Result.class).list();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading results from database.", e);
            this.results = new ArrayList<>();
        }
    }

    private void saveResultToDb(Result result) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(result);
            transaction.commit();
        } catch (HibernateException e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            LOGGER.log(Level.SEVERE, "Error saving result to database.", e);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during result saving.", e);
        }
    }

    public boolean checkArea(double x, double y, double r) {
        //Quadrant 1: Rectangle
        if (x >= 0 && y >= 0) {
            return (x <= r) && (y <= r);
        }

        //Quadrant 2: Triangle
        if (x <= 0 && y >= 0) {
            return y <= (0.5 * x + r / 2.0);
        }

        //Quadrant 4: Quarter-circle
        if (x >= 0 && y <= 0) {
            return (x * x + y * y) <= (r * r);
        }

        //Quadrant 3
        return false;
    }

    public String checkHitAndSave() {
        ensureInitialized();

        if (!validateInputs()) {
            skipCoordinateValidation = false;
            return null;
        }

        long startTime = System.nanoTime();
        boolean hit = checkArea(x, y, r);

        long endTime = System.nanoTime();
        long executionTimeMicro = (endTime - startTime) / 1000;

        Result newResult = new Result(x, y, r, hit, LocalDateTime.now(), executionTimeMicro);
        saveResultToDb(newResult);

        loadResultsFromDb();

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
                        String.format("Check complete: %s (X=%.2f, Y=%.2f, R=%.1f)", hit ? "HIT" : "MISS", x, y, r)));

        skipCoordinateValidation = false;
        return null;
    }

    public void checkHitFromGraph(String newX, String newY) {
        ensureInitialized();

        try {
            this.skipCoordinateValidation = true;

            this.x = Double.parseDouble(newX);
            this.y = Double.parseDouble(newY);

            if (r == null || r < 1.0 || r > 5.0) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Input Required", "Please select a valid Radius R before clicking the graph."));
                this.skipCoordinateValidation = false;
                return;
            }
            checkHitAndSave();

        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid coordinates received from graph click.", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Invalid coordinate data from graph."));
            this.skipCoordinateValidation = false;
        }
    }

    public void clearResults() {
        ensureInitialized();

        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.createQuery("DELETE FROM com.mycompany.model.Result").executeUpdate();
            transaction.commit();
            results = Collections.emptyList();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "All results cleared from database."));
        } catch (HibernateException e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            LOGGER.log(Level.SEVERE, "Error clearing results.", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "DB Error", "Failed to clear results: " + e.getMessage()));
        }
    }

    private boolean validateInputs() {
        FacesContext context = FacesContext.getCurrentInstance();

        if (x == null || y == null || r == null) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Validation", "X, Y, and R must be defined."));
            return false;
        }

        if (r < 1.0 || r > 3.0) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Validation", "R must be between 1 and 3."));
            return false;
        }

        if (skipCoordinateValidation) {
            LOGGER.log(Level.INFO, "Skipping X/Y validation due to graph click.");
            return true;
        }

        if (x < -2.0 || x > 1.5) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Validation", "X must be one of the selected values."));
            return false;
        }

        if (y < -3.0 || y > 3.0) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Validation", "Y must be between -3 and 3."));
            return false;
        }

        return true;
    }

    public String resetForm() {
        this.x = 0.0;
        this.y = 0.0;
        this.r = 1.0;
        FacesContext context = FacesContext.getCurrentInstance();
        Iterator<FacesMessage> globalMessages = context.getMessages(null);
        while (globalMessages.hasNext()) {
            globalMessages.next();
            globalMessages.remove();
        }
        Iterator<String> clientIds = context.getClientIdsWithMessages();
        while (clientIds.hasNext()) {
            String clientId = clientIds.next();
            Iterator<FacesMessage> componentMessages = context.getMessages(clientId);
            while (componentMessages.hasNext()) {
                componentMessages.next();
                componentMessages.remove();
            }
        }
        return null;
    }


    public Double getX() { return x; }
    public void setX(Double x) { this.x = x; }

    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }

    public Double getR() { return r; }
    public void setR(Double r) { this.r = r; }

    public List<Result> getResults() {
        return results;
    }
    public void setResults(List<Result> results) { this.results = results; }
}