package com.example.popmovies.model;

public class UserItem {
    private int idUser;

    private String name, image, email;

    public UserItem(int idUser,String name, String image) {

        this.idUser = idUser;
        this.name = name;
        this.image = image;
    }

    public UserItem(){}

    //region Getter

    public int getIdUser() { return idUser; }

    public String getName() { return name; }

    public String getImage() { return image; }


    public String getEmail() { return email; }

    //endregion

    //region Setters

    public void setIdUser(int idUser) { this.idUser = idUser; }

    public void setName(String name) { this.name = name; }

    public void setImage(String image) { this.image = image; }

    public void setEmail(String email) { this.email = email; }

    //endregion
}
